package com.example.demo.controller;

import com.example.demo.service.SupportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @GetMapping("/support")
    public String index(Authentication authentication, Model model) {
        boolean administrator = isAdministrator(authentication);
        model.addAttribute("claims", supportService.claims(authentication.getName(), administrator));
        model.addAttribute("administrator", administrator);
        model.addAttribute("claimForm", new ClaimForm());
        model.addAttribute("types", List.of("Petición", "Queja", "Reclamo", "Sugerencia"));
        return "support/index";
    }

    @PostMapping("/support")
    public String submit(@Valid @ModelAttribute("claimForm") ClaimForm form, BindingResult result,
                         Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("claims", supportService.claims(authentication.getName(), isAdministrator(authentication)));
            model.addAttribute("administrator", isAdministrator(authentication));
            model.addAttribute("types", List.of("Petición", "Queja", "Reclamo", "Sugerencia"));
            return "support/index";
        }
        try {
            supportService.submitClaim(authentication.getName(), form.getTipo(), form.getDescripcion());
            redirectAttributes.addFlashAttribute("success", "Tu solicitud fue registrada.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/support";
    }

    @PostMapping("/support/{id}/reply")
    public String respond(@PathVariable Long id, String respuesta, RedirectAttributes redirectAttributes) {
        supportService.respond(id, respuesta);
        redirectAttributes.addFlashAttribute("success", "Respuesta guardada.");
        return "redirect:/support";
    }

    @PostMapping("/support/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supportService.deleteClaim(id);
        redirectAttributes.addFlashAttribute("success", "Solicitud eliminada.");
        return "redirect:/support";
    }

    @GetMapping("/admin/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", supportService.ratings());
        return "admin/reviews";
    }

    @PostMapping("/orders/{id}/review")
    public String rateOrder(@PathVariable Long id, @Valid @ModelAttribute("ratingForm") RatingForm form,
                            BindingResult result, Authentication authentication, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "La calificación debe ser de 1 a 5 y el comentario no debe superar 500 caracteres.");
            return "redirect:/orders/" + id;
        }
        supportService.rateDeliveredOrder(authentication.getName(), id, form.getPuntuacion(), form.getComentario());
        redirectAttributes.addFlashAttribute("success", "Gracias por calificar tu pedido.");
        return "redirect:/orders/" + id;
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    public static class ClaimForm {
        @NotBlank
        private String tipo = "Petición";
        @NotBlank @Size(max = 2000)
        private String descripcion;

        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    }

    public static class RatingForm {
        @Min(1) @Max(5)
        private int puntuacion = 5;
        @Size(max = 500)
        private String comentario;

        public int getPuntuacion() { return puntuacion; }
        public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }
        public String getComentario() { return comentario; }
        public void setComentario(String comentario) { this.comentario = comentario; }
    }
}
