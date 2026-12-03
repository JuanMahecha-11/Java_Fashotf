package com.example.demo.controller;

import com.example.demo.model.SolicitudRestaurante;
import com.example.demo.repository.SolicitudRestauranteRepository;
import com.example.demo.repository.UsuarioRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RestaurantRegistrationController {

    private static final Logger logger = LoggerFactory.getLogger(RestaurantRegistrationController.class);
    private final SolicitudRestauranteRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RestaurantRegistrationController(SolicitudRestauranteRepository solicitudRepository,
                                            UsuarioRepository usuarioRepository,
                                            PasswordEncoder passwordEncoder) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register/restaurant")
    public String form(Model model) {
        model.addAttribute("form", new RestaurantRequestForm());
        return "restaurants/register";
    }

    @PostMapping("/register/restaurant")
    public String submit(@Valid @ModelAttribute("form") RestaurantRequestForm form,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "restaurants/register";
        }
        try {
            if (form.getContrasena().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("La contraseña no puede superar 72 bytes UTF-8.");
            }
            String nit = form.getNit().trim().toUpperCase(java.util.Locale.ROOT);
            String correo = form.getCorreo().trim().toLowerCase(java.util.Locale.ROOT);
            if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
                throw new IllegalArgumentException("Ese correo ya está asociado a una cuenta.");
            }
            var byNit = solicitudRepository.findByNitIgnoreCase(nit);
            var byEmail = solicitudRepository.findByCorreoIgnoreCase(correo);
            if (byNit.isPresent() && byEmail.isPresent()
                    && !byNit.get().getId().equals(byEmail.get().getId())) {
                throw new IllegalArgumentException("El NIT y el correo ya pertenecen a solicitudes diferentes.");
            }
            var existing = byNit.or(() -> byEmail);
            if (existing.isPresent()) {
                SolicitudRestaurante request = existing.get();
                if (!"Rechazada".equals(request.getEstado())) {
                    throw new IllegalArgumentException("Ese NIT o correo ya tiene una solicitud.");
                }
                request.actualizarSolicitud(form.getNombre().trim(), nit, correo, form.getTelefono().trim(),
                        form.getDireccion().trim(), form.getCategoria().trim(),
                        passwordEncoder.encode(form.getContrasena()));
            } else {
                solicitudRepository.save(new SolicitudRestaurante(form.getNombre().trim(), nit, correo,
                        form.getTelefono().trim(), form.getDireccion().trim(), form.getCategoria().trim(),
                        passwordEncoder.encode(form.getContrasena())));
            }
            return "redirect:/register/restaurant?submitted";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "restaurants/register";
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Restaurant registration failed because the database rejected the application.", ex);
            model.addAttribute("registrationError", "No se pudo guardar la solicitud. Verifica los datos e inténtalo de nuevo.");
            return "restaurants/register";
        }
    }

    public static class RestaurantRequestForm {
        @NotBlank @Size(max = 150)
        private String nombre;
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9.-]{5,30}$", message = "Escribe un NIT o documento válido.")
        private String nit;
        @NotBlank @Email @Size(max = 150)
        private String correo;
        @NotBlank @Pattern(regexp = "^[0-9+() -]{7,30}$", message = "Escribe un teléfono de contacto válido.")
        private String telefono;
        @NotBlank @Size(max = 255)
        private String direccion;
        @NotBlank @Size(max = 100)
        private String categoria;
        @NotBlank @Size(min = 8, max = 72)
        private String contrasena;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getNit() { return nit; }
        public void setNit(String nit) { this.nit = nit; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getDireccion() { return direccion; }
        public void setDireccion(String direccion) { this.direccion = direccion; }
        public String getCategoria() { return categoria; }
        public void setCategoria(String categoria) { this.categoria = categoria; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    }
}
