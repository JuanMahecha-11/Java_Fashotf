package com.example.demo.controller;

import com.example.demo.repository.EntregaRepository;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/deliveries")
public class DeliveryAdminController {

    private final EntregaRepository entregaRepository;
    private final OrderService orderService;

    public DeliveryAdminController(EntregaRepository entregaRepository, OrderService orderService) {
        this.entregaRepository = entregaRepository;
        this.orderService = orderService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("deliveries", entregaRepository.findAllByOrderByIdDesc());
        model.addAttribute("states", List.of("Pendiente", "En preparación", "En camino", "Entregado", "Cancelado"));
        return "admin/deliveries";
    }

    @PostMapping("/status")
    public String updateStatus(@RequestParam Long orderId, @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        orderService.changeStatus(orderId, status);
        redirectAttributes.addFlashAttribute("success", "Estado de entrega actualizado.");
        return "redirect:/admin/deliveries";
    }
}
