package com.example.demo.service;

import com.example.demo.model.Producto;
import com.example.demo.model.Restaurante;
import com.example.demo.notification.ProductImportCompletedEvent;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.RestauranteRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BulkProductImportService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> REQUIRED_HEADERS =
            Set.of("restauranteid", "nombre", "descripcion", "precio", "stock", "estado");
    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setIgnoreHeaderCase(true)
            .setTrim(true)
            .get();

    private final ProductoRepository productoRepository;
    private final RestauranteRepository restauranteRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BulkProductImportService(ProductoRepository productoRepository,
                                   RestauranteRepository restauranteRepository,
                                   ApplicationEventPublisher eventPublisher) {
        this.productoRepository = productoRepository;
        this.restauranteRepository = restauranteRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ProductImportReport importProducts(MultipartFile file) throws IOException {
        validateFile(file);
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }

        List<String> errors = new ArrayList<>();
        List<ProductRow> rows = new ArrayList<>();
        Set<Long> restaurantIds = new HashSet<>();

        try (CSVParser parser = CSVParser.parse(content, CSV_FORMAT)) {
            validateHeaders(parser.getHeaderMap());
            for (CSVRecord record : parser) {
                int line = (int) parser.getCurrentLineNumber();
                if (!record.isConsistent()) {
                    errors.add(error(line, "se esperaban seis columnas"));
                    continue;
                }
                ProductRow row = parseRow(record, line, errors);
                if (row != null) {
                    rows.add(row);
                    restaurantIds.add(row.restaurantId());
                }
            }
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new IllegalArgumentException("No se pudo leer el archivo CSV.", exception);
        }

        Map<Long, Restaurante> restaurants = restauranteRepository.findAllById(restaurantIds).stream()
                .collect(Collectors.toMap(Restaurante::getId, Function.identity()));
        List<Producto> validProducts = new ArrayList<>();
        for (ProductRow row : rows) {
            Restaurante restaurant = restaurants.get(row.restaurantId());
            if (restaurant == null) {
                errors.add(error(row.line(), "el restaurante indicado no existe"));
                continue;
            }
            validProducts.add(new Producto(restaurant, row.name(), row.description(), row.price(),
                    row.stock(), row.active()));
        }

        if (!validProducts.isEmpty()) {
            productoRepository.saveAll(validProducts);
            productoRepository.flush();
        }
        ProductImportReport report = new ProductImportReport(validProducts.size(), errors);
        eventPublisher.publishEvent(new ProductImportCompletedEvent(report.getGuardadas(), errors.size()));
        return report;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Selecciona un archivo CSV que no esté vacío.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new MaxUploadSizeExceededException(MAX_FILE_SIZE);
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("El archivo debe tener extensión .csv.");
        }
    }

    private void validateHeaders(Map<String, Integer> headers) {
        Set<String> actualHeaders = headers == null ? Set.of() : headers.keySet().stream()
                .map(header -> header.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        if (headers == null || headers.size() != REQUIRED_HEADERS.size()
                || !actualHeaders.equals(REQUIRED_HEADERS)) {
            throw new IllegalArgumentException(
                    "El CSV debe incluir las columnas: restauranteId,nombre,descripcion,precio,stock,estado.");
        }
    }

    private ProductRow parseRow(CSVRecord record, int line, List<String> errors) {
        String name = record.get("nombre");
        String description = record.get("descripcion");
        String state = record.get("estado").toLowerCase(Locale.ROOT);
        Long restaurantId = parseLong(record.get("restauranteId"));
        BigDecimal price = parseDecimal(record.get("precio"));
        Integer stock = parseInteger(record.get("stock"));
        List<String> problems = new ArrayList<>();

        if (restaurantId == null || restaurantId <= 0) {
            problems.add("el id del restaurante debe ser un número positivo");
        }
        if (name.isBlank()) {
            problems.add("el nombre es obligatorio");
        } else if (name.length() > 150) {
            problems.add("el nombre no puede superar 150 caracteres");
        }
        if (description.length() > 5000) {
            problems.add("la descripción no puede superar 5000 caracteres");
        }
        if (price == null || price.signum() <= 0 || price.precision() > 12 || price.scale() > 2) {
            problems.add("el precio debe ser numérico, positivo y tener máximo dos decimales");
        }
        if (stock == null || stock < 0) {
            problems.add("el stock debe ser un número entero mayor o igual a cero");
        }
        if (!state.equals("true") && !state.equals("false")) {
            problems.add("el estado debe ser true o false");
        }
        if (!problems.isEmpty()) {
            errors.add(error(line, String.join("; ", problems)));
            return null;
        }
        return new ProductRow(line, restaurantId, name, description, price, stock,
                Boolean.parseBoolean(state));
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private BigDecimal parseDecimal(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String error(int line, String message) {
        return "Línea " + line + ": " + message;
    }

    private record ProductRow(int line, long restaurantId, String name, String description,
                              BigDecimal price, int stock, boolean active) {
    }
}
