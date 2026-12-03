package com.example.demo.controller;

import com.example.demo.service.CatalogService;
import com.example.demo.service.AdminManagementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/restaurants")
public class RestaurantController {

    private final CatalogService catalogService;
    private final AdminManagementService adminManagementService;

    public RestaurantController(CatalogService catalogService, AdminManagementService adminManagementService) {
        this.catalogService = catalogService;
        this.adminManagementService = adminManagementService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("restaurants", catalogService.allRestaurants());
        model.addAttribute("pendingRestaurantRequests", adminManagementService.pendingRestaurantRequests());
        model.addAttribute("form", new RestaurantForm());
        return "restaurants/list";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") RestaurantForm form,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("restaurants", catalogService.allRestaurants());
            model.addAttribute("pendingRestaurantRequests", adminManagementService.pendingRestaurantRequests());
            return "restaurants/list";
        }
        catalogService.createRestaurant(form.getNombre(), form.getTelefono(), form.getHorario());
        redirectAttributes.addFlashAttribute("success", "Restaurante creado.");
        return "redirect:/restaurants";
    }

    public static class RestaurantForm {
        @NotBlank
        @Size(max = 150)
        private String nombre;
        @Size(max = 30)
        private String telefono;
        @Size(max = 100)
        private String horario;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getHorario() { return horario; }
        public void setHorario(String horario) { this.horario = horario; }
    }
}
