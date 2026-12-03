package com.example.demo.controller;

import com.example.demo.service.RegistrationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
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
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult bindingResult, Model model) {
        if (!Objects.equals(form.getContrasena(), form.getConfirmacion())) {
            bindingResult.rejectValue("confirmacion", "mismatch", "Las contraseñas no coinciden.");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            registrationService.register(form.getNombreCompleto(), form.getCorreo(), form.getTelefono(),
                    form.getDireccion(), form.getContrasena());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "register";
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Customer registration failed because the database rejected the profile.", ex);
            model.addAttribute("registrationError", "No se pudo guardar el registro. Verifica los datos e inténtalo de nuevo.");
            return "register";
        }
        return "redirect:/login?registered";
    }

    public static class RegistrationForm {
        @NotBlank
        @Size(min = 3, max = 201)
        private String nombreCompleto;

        @NotBlank
        @Email
        @Size(max = 150)
        private String correo;

        @NotBlank
        @Pattern(regexp = "^[0-9+() .-]{7,20}$", message = "Escribe un teléfono colombiano válido de 10 dígitos, con +57 opcional.")
        private String telefono;

        @NotBlank
        @Size(max = 255)
        private String direccion;

        @NotBlank
        @Size(min = 8, max = 72)
        private String contrasena;

        @NotBlank
        private String confirmacion;

        @AssertTrue(message = "Debes aceptar los términos y la política de privacidad.")
        private boolean terminos;

        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getDireccion() { return direccion; }
        public void setDireccion(String direccion) { this.direccion = direccion; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
        public String getConfirmacion() { return confirmacion; }
        public void setConfirmacion(String confirmacion) { this.confirmacion = confirmacion; }
        public boolean isTerminos() { return terminos; }
        public void setTerminos(boolean terminos) { this.terminos = terminos; }
    }
}
