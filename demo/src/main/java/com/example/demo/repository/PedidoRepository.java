package com.example.demo.repository;

import com.example.demo.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "detalles.producto", "pago", "entrega"})
    List<Pedido> findAllByOrderByFechaPedidoDesc();

    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "detalles.producto", "pago", "entrega"})
    List<Pedido> findByCliente_Usuario_CorreoIgnoreCaseOrderByFechaPedidoDesc(String correo);

    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "pago", "entrega"})
    List<Pedido> findTop5ByCliente_Usuario_CorreoIgnoreCaseOrderByFechaPedidoDesc(String correo);

    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "detalles.producto", "pago", "entrega"})
    List<Pedido> findByCliente_Usuario_CorreoIgnoreCaseAndEstadoInOrderByFechaPedidoDesc(
            String correo, List<String> estados);

    long countByCliente_Id(Long customerId);

    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "detalles.producto", "pago", "entrega"})
    Optional<Pedido> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"cliente.usuario", "restaurante", "detalles.producto", "pago", "entrega"})
    List<Pedido> findByEstadoOrderByFechaPedidoDesc(String estado);
    @Query("select p.estado, count(p.id), coalesce(sum(p.total), 0) from Pedido p group by p.estado order by p.estado")
    List<Object[]> summarizeByState();

    @Query("""
            select r.id, r.nombre, count(distinct p.id),
                   coalesce(sum(case when p.estado <> 'Cancelado' then p.total else 0 end), 0)
            from Restaurante r left join Pedido p on p.restaurante = r
            group by r.id, r.nombre
            order by sum(case when p.estado <> 'Cancelado' then p.total else 0 end) desc, r.nombre
            """)
    List<Object[]> summarizeRevenueByRestaurant();
}
