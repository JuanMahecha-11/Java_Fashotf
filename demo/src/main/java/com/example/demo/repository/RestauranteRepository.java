package com.example.demo.repository;

import com.example.demo.model.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {
    List<Restaurante> findByEstadoTrueOrderByNombreAsc();
}
