package com.example.demo.repository;

import com.example.demo.model.Repartidor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepartidorRepository extends JpaRepository<Repartidor, Long> {
    @EntityGraph(attributePaths = "usuario")
    Optional<Repartidor> findByUsuario_CorreoIgnoreCase(String correo);
    Optional<Repartidor> findByUsuario_Id(Long usuarioId);
    boolean existsByUsuario_CorreoIgnoreCase(String correo);
    boolean existsByDocumentoIdentidadIgnoreCase(String documentoIdentidad);

    @EntityGraph(attributePaths = "usuario")
    List<Repartidor> findAllByOrderByIdDesc();
}
