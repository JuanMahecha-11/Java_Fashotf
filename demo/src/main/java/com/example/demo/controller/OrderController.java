package com.example.demo.controller;

import com.example.demo.service.CatalogService;
import com.example.demo.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final List<String> STATES =
            List.of("Pendiente", "En preparación", "En camino", "Entregado", "Cancelado");

    private final OrderService orderService;
    private final CatalogService catalogService;

    public OrderController(OrderService orderService, CatalogService catalogService) {
        this.orderService = orderService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String list(Authentication authentication, Model model) {
        boolean administrator = isAdministrator(authentication);
        model.addAttribute("orders", orderService.listOrders(authentication.getName(), administrator));
        model.addAttribute("states", STATES);
        return "orders/list";
    }

    @GetMapping("/new")
    public String newOrder(@RequestParam(required = false) Long product, Model model) {
        OrderForm form = new OrderForm();
        if (product != null && catalogService.availableProducts().stream().anyMatch(item -> item.getId().equals(product))) {
            form.setProductId(product);
        }
        model.addAttribute("form", form);
        model.addAttribute("products", catalogService.availableProducts());
        return "orders/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") OrderForm form, BindingResult result,
                         Authentication authentication, Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("products", catalogService.availableProducts());
            return "orders/form";
        }
        try {
            var pedido = orderService.placeOrder(authentication.getName(), form.getProductId(),
                    form.getCantidad(), form.getMetodoPago());
            redirectAttributes.addFlashAttribute("success", "Pedido creado correctamente.");
            return "redirect:/orders/" + pedido.getId();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("orderError", ex.getMessage());
            model.addAttribute("products", catalogService.availableProducts());
            return "orders/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        var pedido = orderService.getOrder(id, authentication.getName(), isAdministrator(authentication));
        model.addAttribute("order", pedido);
        model.addAttribute("states", STATES);
        return "orders/detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam String estado,
                               RedirectAttributes redirectAttributes) {
        orderService.changeStatus(id, estado);
        redirectAttributes.addFlashAttribute("success", "Estado actualizado.");
        return "redirect:/orders/" + id;
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    public static class OrderForm {
        @NotNull
        private Long productId;
        @Min(1)
        private int cantidad = 1;
        private String metodoPago = "Efectivo";

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public String getMetodoPago() { return metodoPago; }
        public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    }
}
