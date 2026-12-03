package com.example.demo.controller;

import com.example.demo.model.Entrega;
import com.example.demo.model.Pedido;
import com.example.demo.service.OrderService;
import com.example.demo.service.RiderService;
import com.example.demo.service.AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class TrackingController {

    private final OrderService orderService;
    private final RiderService riderService;
    private final AccountService accountService;

    public TrackingController(OrderService orderService, RiderService riderService, AccountService accountService) {
        this.orderService = orderService;
        this.riderService = riderService;
        this.accountService = accountService;
    }

    @GetMapping("/tracking")
    public String trackingHub(Authentication authentication, Model model) {
        boolean customer = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CLIENTE"));
        boolean rider = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_REPARTIDOR"));
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (administrator) {
            return "redirect:/admin/deliveries";
        }
        model.addAttribute("customer", customer);
        model.addAttribute("rider", rider);
        if (customer) {
            model.addAttribute("orders", accountService.activeCustomerOrders(authentication.getName()));
        } else if (rider) {
            model.addAttribute("deliveries", accountService.activeRiderDeliveries(authentication.getName()));
        }
        return "tracking/index";
    }

    @GetMapping("/orders/{id}/tracking")
    public String trackingPage(@PathVariable Long id, Authentication authentication, Model model) {
        var delivery = authorizedDelivery(id, authentication);
        model.addAttribute("order", delivery.getPedido());
        model.addAttribute("delivery", delivery);
        model.addAttribute("rider", authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_REPARTIDOR")));
        return "orders/tracking";
    }

    @GetMapping("/api/orders/{id}/tracking")
    @ResponseBody
    public TrackingSnapshot trackingStatus(@PathVariable Long id, Authentication authentication) {
        var delivery = authorizedDelivery(id, authentication);
        var customer = delivery.getPedido().getCliente();
        return new TrackingSnapshot(delivery.getEstadoEntrega(), delivery.getLatitudRepartidor(),
                delivery.getLongitudRepartidor(), delivery.getFechaActualizacionUbicacion(),
                customer.getLatitud(), customer.getLongitud());
    }

    @PostMapping("/orders/{id}/customer-location")
    public String updateCustomerLocation(@PathVariable Long id, @RequestParam double latitude,
                                         @RequestParam double longitude, Authentication authentication) {
        orderService.updateCustomerLocation(id, authentication.getName(), latitude, longitude);
        return "redirect:/orders/" + id + "/tracking";
    }

    private Entrega authorizedDelivery(Long id, Authentication authentication) {
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
        boolean rider = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_REPARTIDOR"));
        if (rider) {
            return riderService.assignedDeliveryForOrder(authentication.getName(), id);
        }
        Pedido order = orderService.getOrder(id, authentication.getName(), administrator);
        if (order.getEntrega() == null) {
            throw new IllegalStateException("Este pedido todavía no tiene una entrega.");
        }
        return order.getEntrega();
    }

    public record TrackingSnapshot(String status, java.math.BigDecimal riderLatitude,
                                   java.math.BigDecimal riderLongitude,
                                   java.time.LocalDateTime locationUpdatedAt,
                                   java.math.BigDecimal customerLatitude,
                                   java.math.BigDecimal customerLongitude) {
    }
}
