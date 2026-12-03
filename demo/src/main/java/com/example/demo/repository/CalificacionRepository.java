package com.example.demo.repository;

import com.example.demo.model.Calificacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {
    @EntityGraph(attributePaths = {"cliente.usuario"})
    List<Calificacion> findAllByOrderByFechaDesc();
}
