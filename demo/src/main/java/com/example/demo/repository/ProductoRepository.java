package com.example.demo.repository;

import com.example.demo.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @EntityGraph(attributePaths = "restaurante")
    List<Producto> findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(int stock);

    @EntityGraph(attributePaths = "restaurante")
    List<Producto> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "restaurante")
    Optional<Producto> findWithRestaurantById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p join fetch p.restaurante where p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);
}
