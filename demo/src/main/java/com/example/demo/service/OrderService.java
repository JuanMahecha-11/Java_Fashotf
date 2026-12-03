package com.example.demo.service;

import com.example.demo.model.Cliente;
import com.example.demo.model.Pedido;
import com.example.demo.model.Producto;
import com.example.demo.model.Venta;
import com.example.demo.notification.OrderCreatedEvent;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.ProductoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OrderService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.19");
    private static final Set<String> ALLOWED_STATES =
            Set.of("Pendiente", "En preparación", "En camino", "Entregado", "Cancelado");
    private static final Set<String> ALLOWED_PAYMENT_METHODS = Set.of("Efectivo", "Tarjeta");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                       ClienteRepository clienteRepository, ApplicationEventPublisher eventPublisher) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Pedido placeOrder(String email, Long productId, int quantity, String paymentMethod) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (paymentMethod != null && !paymentMethod.isBlank()
                && !ALLOWED_PAYMENT_METHODS.contains(paymentMethod)) {
            throw new IllegalArgumentException("Selecciona un método de pago válido.");
        }
        Cliente cliente = clienteRepository.findByUsuario_CorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("La cuenta no tiene un perfil de cliente."));
        Producto producto = productoRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no existe."));
        if (!producto.isEstado() || !producto.getRestaurante().isEstado()) {
            throw new IllegalArgumentException("El producto o restaurante ya no está disponible.");
        }
        if (producto.getStock() < quantity) {
            throw new IllegalArgumentException("La cantidad solicitada supera el stock disponible.");
        }
        producto.descontarStock(quantity);
        BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal impuestos = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        Pedido pedido = new Pedido(cliente, producto.getRestaurante(), subtotal, impuestos);
        pedido.agregarDetalle(new Venta(producto, quantity, producto.getPrecio()));
        pedido.crearPago(paymentMethod == null || paymentMethod.isBlank() ? "Efectivo" : paymentMethod);
        pedido.crearEntrega();
        Pedido savedOrder = pedidoRepository.save(pedido);
        eventPublisher.publishEvent(new OrderCreatedEvent(savedOrder.getId(),
                cliente.getUsuario().getNombre()));
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listOrders(String email, boolean administrator) {
        return administrator
                ? pedidoRepository.findAllByOrderByFechaPedidoDesc()
                : pedidoRepository.findByCliente_Usuario_CorreoIgnoreCaseOrderByFechaPedidoDesc(email);
    }

    @Transactional(readOnly = true)
    public Pedido getOrder(Long id, String email, boolean administrator) {
        Pedido pedido = pedidoRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe."));
        if (!administrator && !pedido.getCliente().getUsuario().getCorreo().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("No tienes permiso para consultar este pedido.");
        }
        return pedido;
    }

    @Transactional
    public void changeStatus(Long id, String status) {
        if (!ALLOWED_STATES.contains(status)) {
            throw new IllegalArgumentException("Selecciona un estado de pedido válido.");
        }
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe."));
        pedido.cambiarEstado(status);
    }

    @Transactional
    public void updateCustomerLocation(Long orderId, String email, double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90
                || !Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Las coordenadas no son válidas.");
        }
        Pedido pedido = pedidoRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe."));
        if (!pedido.getCliente().getUsuario().getCorreo().toLowerCase(Locale.ROOT)
                .equals(email.toLowerCase(Locale.ROOT))) {
            throw new AccessDeniedException("No puedes actualizar la ubicación de otro cliente.");
        }
        if (Set.of("Entregado", "Cancelado").contains(pedido.getEstado())) {
            throw new IllegalStateException("El pedido ya finalizó y no requiere ubicación.");
        }
        pedido.getCliente().actualizarCoordenadas(BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude));
    }
}
