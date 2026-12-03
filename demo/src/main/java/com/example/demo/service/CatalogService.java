package com.example.demo.service;

import com.example.demo.model.Producto;
import com.example.demo.model.Restaurante;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.RestauranteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CatalogService {

    private final ProductoRepository productoRepository;
    private final RestauranteRepository restauranteRepository;

    public CatalogService(ProductoRepository productoRepository, RestauranteRepository restauranteRepository) {
        this.productoRepository = productoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> availableProducts() {
        return productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(0).stream()
                .filter(producto -> producto.getRestaurante().isEstado())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Producto> allProducts() {
        return productoRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Restaurante> activeRestaurants() {
        return restauranteRepository.findByEstadoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Restaurante> allRestaurants() {
        List<Restaurante> restaurants = new ArrayList<>(restauranteRepository.findAll());
        restaurants.sort((first, second) -> first.getNombre().compareTo(second.getNombre()));
        return restaurants;
    }

    @Transactional(readOnly = true)
    public Producto findProduct(Long id) {
        return productoRepository.findWithRestaurantById(id)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
    }

    @Transactional
    public void saveProduct(Long id, Long restaurantId, String name, String description,
                            BigDecimal price, int stock, boolean active) {
        if (price == null || price.signum() <= 0 || stock < 0 || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Revisa el nombre, precio y stock del producto.");
        }
        Restaurante restaurante = restauranteRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un restaurante válido."));
        Producto producto = id == null ? new Producto(restaurante, name.trim(), description,
                price, stock, active) : productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El producto ya no existe."));
        if (id != null) {
            producto.actualizar(restaurante, name.trim(), description, price, stock, active);
        }
        productoRepository.save(producto);
    }

    @Transactional
    public void deactivateProduct(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El producto ya no existe."));
        producto.actualizar(producto.getRestaurante(), producto.getNombre(), producto.getDescripcion(),
                producto.getPrecio(), producto.getStock(), false);
    }

    @Transactional
    public void createRestaurant(String name, String phone, String schedule) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del restaurante es obligatorio.");
        }
        restauranteRepository.save(new Restaurante(name.trim(), phone, schedule, true));
    }

}
