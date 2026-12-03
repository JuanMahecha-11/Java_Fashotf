package com.example.demo;

import com.example.demo.model.Pedido;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.OrderService;
import com.example.demo.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class OrderServiceIntegrationTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void createsOrderAndDecreasesStockAtomically() {
        String email = "test-" + UUID.randomUUID() + "@fashotf.local";
        registrationService.register("Test Cliente", email, "3001112233",
                "Calle 1", "ClaveSegura123");
        var product = productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(1).get(0);
        int stockBefore = product.getStock();
        BigDecimal unitPrice = product.getPrecio();

        Pedido pedido = orderService.placeOrder(email, product.getId(), 2, "Efectivo");

        assertEquals(unitPrice.multiply(BigDecimal.valueOf(2)), pedido.getSubtotal());
        assertEquals(pedido.getSubtotal().multiply(new BigDecimal("0.19")).setScale(2),
                pedido.getImpuestos());
        assertEquals(1, pedido.getDetalles().size());
        assertNotNull(pedido.getEntrega());
        assertEquals(stockBefore - 2, productoRepository.findById(product.getId()).orElseThrow().getStock());
        assertEquals(pedido.getId(), orderService.getOrder(pedido.getId(), email, false).getId());
        assertThrows(AccessDeniedException.class,
                () -> orderService.getOrder(pedido.getId(), "other@fashotf.local", false));
    }
}
