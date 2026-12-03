package com.example.demo.controller;

import com.example.demo.service.RiderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RiderController {

    private static final Logger logger = LoggerFactory.getLogger(RiderController.class);
    private final RiderService riderService;

    public RiderController(RiderService riderService) {
        this.riderService = riderService;
    }

    @GetMapping("/register/rider")
    public String registrationForm(Model model) {
        model.addAttribute("form", new RiderRegistrationForm());
        return "rider/register";
    }

    @PostMapping("/register/rider")
    public String register(@Valid @ModelAttribute("form") RiderRegistrationForm form,
                           BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "rider/register";
        }
        try {
            riderService.register(form.getNombreCompleto(), form.getCorreo(), form.getTelefono(),
                    form.getDocumentoIdentidad(), form.getContrasena(), form.getPlaca(), form.getTipoVehiculo());
            return "redirect:/login?registered";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "rider/register";
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Rider registration failed because the database rejected the profile.", ex);
            model.addAttribute("registrationError", "No se pudo guardar el registro. Verifica los datos e inténtalo de nuevo.");
            return "rider/register";
        }
    }

    @GetMapping("/rider")
    public String dashboard(org.springframework.security.core.Authentication authentication, Model model) {
        var rider = riderService.findByEmail(authentication.getName());
        model.addAttribute("rider", rider);
        model.addAttribute("deliveries", riderService.assignedDeliveries(authentication.getName()));
        model.addAttribute("pendingDeliveries", rider.isDisponible() ? riderService.pendingDeliveries() : java.util.List.of());
        return "rider/dashboard";
    }

    @PostMapping("/rider/deliveries/{id}/take")
    public String takeDelivery(@PathVariable Long id, org.springframework.security.core.Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        riderService.takeDelivery(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("success", "Entrega asignada a tu ruta.");
        return "redirect:/rider";
    }

    @PostMapping("/rider/deliveries/{id}/finish")
    public String finishDelivery(@PathVariable Long id, org.springframework.security.core.Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        riderService.finishDelivery(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("success", "Entrega finalizada.");
        return "redirect:/rider";
    }

    @PostMapping("/rider/deliveries/{id}/location")
    public String updateLocation(@PathVariable Long id, double latitude, double longitude,
                                 org.springframework.security.core.Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        riderService.updateLocation(authentication.getName(), id, latitude, longitude);
        redirectAttributes.addFlashAttribute("success", "Ubicación actualizada.");
        return "redirect:/rider";
    }

    public static class RiderRegistrationForm {
        @NotBlank @Size(min = 3, max = 201)
        private String nombreCompleto;
        @NotBlank @Email @Size(max = 150)
        private String correo;
        @NotBlank @Pattern(regexp = "^[0-9+() .-]{7,20}$", message = "Escribe un teléfono colombiano válido de 10 dígitos, con +57 opcional.")
        private String telefono;
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9.-]{5,30}$", message = "Escribe un documento válido.")
        private String documentoIdentidad;
        @NotBlank @Size(min = 8, max = 72)
        private String contrasena;
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{5,20}$", message = "Escribe una placa válida.")
        private String placa;
        @NotBlank @Size(max = 50)
        private String tipoVehiculo = "Motocicleta";

        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getDocumentoIdentidad() { return documentoIdentidad; }
        public void setDocumentoIdentidad(String documentoIdentidad) { this.documentoIdentidad = documentoIdentidad; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
        public String getPlaca() { return placa; }
        public void setPlaca(String placa) { this.placa = placa; }
        public String getTipoVehiculo() { return tipoVehiculo; }
        public void setTipoVehiculo(String tipoVehiculo) { this.tipoVehiculo = tipoVehiculo; }
    }
}
