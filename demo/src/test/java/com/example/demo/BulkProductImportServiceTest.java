package com.example.demo;

import com.example.demo.model.Producto;
import com.example.demo.model.Restaurante;
import com.example.demo.notification.ProductImportCompletedEvent;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.RestauranteRepository;
import com.example.demo.service.BulkProductImportService;
import com.example.demo.service.ProductImportReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BulkProductImportServiceTest {

    private ProductoRepository productRepository;
    private RestauranteRepository restaurantRepository;
    private ApplicationEventPublisher eventPublisher;
    private BulkProductImportService service;
    private Restaurante restaurant;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductoRepository.class);
        restaurantRepository = mock(RestauranteRepository.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        restaurant = mock(Restaurante.class);
        when(restaurant.getId()).thenReturn(1L);
        when(restaurantRepository.findAllById(any())).thenReturn(List.of(restaurant));
        service = new BulkProductImportService(productRepository, restaurantRepository, eventPublisher);
    }

    @Test
    void importsQuotedCsvRowsAndReportsInvalidRowsByLine() throws IOException {
        String csv = "\uFEFFrestauranteId,nombre,descripcion,precio,stock,estado\n"
                + "1,\"Hamburguesa, clásica\",\"Carne, queso\",18000.00,4,true\n"
                + "1,,\"Sin nombre\",5000,1,true\n"
                + "1,\"" + "N".repeat(151) + "\",Descripción,5000,1,true\n"
                + "1,\"Columnas incompletas\",";
        MockMultipartFile file = csv(csv);

        ProductImportReport report = service.importProducts(file);

        assertEquals(1, report.getGuardadas());
        assertEquals(3, report.getErrores().size());
        org.assertj.core.api.Assertions.assertThat(report.getErrores())
                .anySatisfy(error -> org.assertj.core.api.Assertions.assertThat(error)
                        .contains("Línea 3", "nombre es obligatorio"))
                .anySatisfy(error -> org.assertj.core.api.Assertions.assertThat(error)
                        .contains("Línea 4", "150 caracteres"))
                .anySatisfy(error -> org.assertj.core.api.Assertions.assertThat(error)
                        .contains("Línea 5", "se esperaban seis columnas"));
        verify(productRepository).saveAll(org.mockito.ArgumentMatchers.<Iterable<Producto>>argThat(products -> {
            Producto product = products.iterator().next();
            return product.getNombre().equals("Hamburguesa, clásica")
                    && product.getDescripcion().equals("Carne, queso");
        }));
        verify(productRepository).flush();
        verify(eventPublisher).publishEvent(new ProductImportCompletedEvent(1, 3));
    }

    @Test
    void rejectsEmptyFilesAndUnexpectedHeaders() {
        assertThrows(IllegalArgumentException.class,
                () -> service.importProducts(new MockMultipartFile("archivo", "empty.csv",
                        "text/csv", new byte[0])));
        assertThrows(IllegalArgumentException.class,
                () -> service.importProducts(csv("nombre,precio\nProducto,1000")));
    }

    @Test
    void rejectsFilesAboveFiveMegabytesWithPayloadTooLarge() {
        MockMultipartFile file = new MockMultipartFile("archivo", "productos.csv", "text/csv",
                new byte[5 * 1024 * 1024 + 1]);

        assertThrows(org.springframework.web.multipart.MaxUploadSizeExceededException.class,
                () -> service.importProducts(file));
    }

    private MockMultipartFile csv(String content) {
        return new MockMultipartFile("archivo", "productos.csv", "text/csv",
                content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
