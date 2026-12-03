package com.example.demo.repository;

import com.example.demo.model.Vehiculo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    @EntityGraph(attributePaths = {"repartidor.usuario"})
    List<Vehiculo> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"repartidor.usuario"})
    List<Vehiculo> findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(String email);

    Optional<Vehiculo> findByPlacaIgnoreCase(String placa);
    boolean existsByPlacaIgnoreCase(String placa);
    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Long id);
}
