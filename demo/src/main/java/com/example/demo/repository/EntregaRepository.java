package com.example.demo.repository;

import com.example.demo.model.Entrega;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante", "repartidor.usuario"})
    List<Entrega> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante"})
    List<Entrega> findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante", "repartidor.usuario"})
    List<Entrega> findByRepartidor_Usuario_CorreoIgnoreCaseAndEstadoEntregaInOrderByIdDesc(
            String email, List<String> estados);

    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante"})
    @Query("select e from Entrega e where e.repartidor is null and e.estadoEntrega = 'Pendiente' order by e.id")
    List<Entrega> findPendingDeliveries();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante", "repartidor"})
    @Query("select e from Entrega e where e.id = :id")
    Optional<Entrega> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"pedido.cliente.usuario", "pedido.restaurante", "repartidor.usuario"})
    Optional<Entrega> findByPedido_Id(Long orderId);
}
