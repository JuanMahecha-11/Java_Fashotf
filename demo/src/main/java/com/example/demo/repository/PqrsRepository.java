package com.example.demo.repository;

import com.example.demo.model.Pqrs;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PqrsRepository extends JpaRepository<Pqrs, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<Pqrs> findAllByOrderByFechaReclamoDesc();

    @EntityGraph(attributePaths = "usuario")
    List<Pqrs> findByUsuario_CorreoIgnoreCaseOrderByFechaReclamoDesc(String email);
}
