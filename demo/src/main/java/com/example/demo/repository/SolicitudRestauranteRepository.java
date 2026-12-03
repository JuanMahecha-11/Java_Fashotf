package com.example.demo.repository;

import com.example.demo.model.SolicitudRestaurante;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudRestauranteRepository extends JpaRepository<SolicitudRestaurante, Long> {
    java.util.Optional<SolicitudRestaurante> findByNitIgnoreCase(String nit);
    java.util.Optional<SolicitudRestaurante> findByCorreoIgnoreCase(String correo);
    java.util.List<SolicitudRestaurante> findByEstadoOrderByFechaSolicitudAsc(String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select request from SolicitudRestaurante request where request.id = :id")
    java.util.Optional<SolicitudRestaurante> findByIdForUpdate(@Param("id") Long id);
}
