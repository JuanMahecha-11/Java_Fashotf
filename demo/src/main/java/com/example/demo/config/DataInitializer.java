package com.example.demo.config;

import com.example.demo.model.Producto;
import com.example.demo.model.Restaurante;
import com.example.demo.model.Role;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.RestauranteRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(
            RoleRepository roleRepository,
            RestauranteRepository restauranteRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${fashotf.admin.email:}") String adminEmail,
            @Value("${fashotf.admin.password:}") String adminPassword) {
        return args -> {
            for (String name : List.of("Administrador", "Cliente", "Repartidor", "Restaurante")) {
                roleRepository.findByTipoRol(name).orElseGet(() ->
                        roleRepository.save(new Role(name, true, "Rol " + name)));
            }

            if (restauranteRepository.count() == 0) {
                Restaurante burger = restauranteRepository.save(
                        new Restaurante("Fashotf Burger", "3001112233", "10:00 - 22:00", true));
                Restaurante pizza = restauranteRepository.save(
                        new Restaurante("Pizza Fashotf", "3004445566", "11:00 - 23:00", true));
                productoRepository.saveAll(List.of(
                        new Producto(burger, "Hamburguesa Clásica", "Carne, queso, tomate y lechuga",
                                new BigDecimal("15000.00"), 50, true),
                        new Producto(burger, "Hamburguesa Especial", "Hamburguesa especial Fashotf",
                                new BigDecimal("20000.00"), 30, true),
                        new Producto(pizza, "Pizza Personal", "Pizza personal de queso",
                                new BigDecimal("14000.00"), 40, true),
                        new Producto(pizza, "Pizza Familiar", "Pizza familiar de queso y pepperoni",
                                new BigDecimal("30000.00"), 25, true)));
            }

            if (!adminEmail.isBlank() && !adminPassword.isBlank()
                    && usuarioRepository.findByCorreoIgnoreCase(adminEmail).isEmpty()) {
                Role adminRole = roleRepository.findByTipoRol("Administrador")
                        .orElseThrow(() -> new IllegalStateException("Falta el rol Administrador"));
                Usuario admin = new Usuario(adminRole, "Administrador", "Fashotf", adminEmail,
                        null, passwordEncoder.encode(adminPassword), true);
                usuarioRepository.save(admin);
            }
        };
    }
}
