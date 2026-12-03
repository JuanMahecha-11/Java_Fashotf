package com.example.demo.repository;

import com.example.demo.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    @EntityGraph(attributePaths = "usuario")
    Optional<Cliente> findByUsuario_CorreoIgnoreCase(String correo);
    Optional<Cliente> findByUsuario_Id(Long usuarioId);

    @EntityGraph(attributePaths = "usuario")
    java.util.List<Cliente> findAllByOrderByIdDesc();
}
