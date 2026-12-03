package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.service.AdminManagementService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminManagementService adminService;

    public AdminController(AdminManagementService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("users", adminService.users());
        model.addAttribute("roles", adminService.roles());
        model.addAttribute("clients", adminService.clients());
        model.addAttribute("riders", adminService.riders());
        model.addAttribute("vehicles", adminService.vehicles());
        model.addAttribute("restaurants", adminService.restaurants());
        model.addAttribute("pendingRestaurantRequests", adminService.pendingRestaurantRequests());
        model.addAttribute("vehicleStates", java.util.List.of("Disponible", "En uso", "Mantenimiento"));
        return "admin/index";
    }

    @PostMapping("/restaurant-requests/{id}/approve")
    public String approveRestaurantRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.approveRestaurantRequest(id);
            redirectAttributes.addFlashAttribute("success",
                    "Restaurante aprobado. Ya puede iniciar sesión con el correo y la contraseña registrados.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/restaurant-requests/{id}/reject")
    public String rejectRestaurantRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.rejectRestaurantRequest(id);
            redirectAttributes.addFlashAttribute("success", "La solicitud de restaurante fue rechazada.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("form", new UserForm());
        model.addAttribute("roles", activeRoles());
        return "admin/user-form";
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        var user = adminService.user(id);
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setRoleId(user.getRol().getId());
        form.setNombre(user.getNombre());
        form.setApellido(user.getApellido());
        form.setCorreo(user.getCorreo());
        form.setTelefono(user.getTelefono());
        adminService.clients().stream()
                .filter(client -> client.getUsuario().getId().equals(id))
                .findFirst().ifPresent(client -> form.setDireccion(client.getDireccion()));
        form.setEstado(user.isEstado());
        model.addAttribute("form", form);
        model.addAttribute("roles", activeRoles());
        return "admin/user-form";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute("form") UserForm form, Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            adminService.saveUser(form.getId(), form.getRoleId(), form.getNombre(), form.getApellido(),
                    form.getCorreo(), form.getTelefono(), form.getDireccion(), form.getContrasena(), form.isEstado());
            redirectAttributes.addFlashAttribute("success", "Usuario guardado correctamente.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            model.addAttribute("roles", activeRoles());
            return "admin/user-form";
        }
    }

    @PostMapping("/users/{id}/status")
    public String setUserStatus(@PathVariable Long id, @RequestParam boolean active,
                                Authentication authentication, RedirectAttributes redirectAttributes) {
        var user = adminService.user(id);
        if (!active && user.getCorreo().equalsIgnoreCase(authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin";
        }
        adminService.setUserActive(id, active);
        redirectAttributes.addFlashAttribute("success", "Estado del usuario actualizado.");
        return "redirect:/admin";
    }

    @GetMapping("/roles/new")
    public String newRole(Model model) {
        model.addAttribute("form", new RoleForm());
        return "admin/role-form";
    }

    @GetMapping("/roles/{id}/edit")
    public String editRole(@PathVariable Long id, Model model) {
        Role role = adminService.role(id);
        RoleForm form = new RoleForm();
        form.setId(role.getId());
        form.setTipoRol(role.getTipoRol());
        form.setDescripcion(role.getDescripcion());
        form.setActivo(role.isActivo());
        model.addAttribute("form", form);
        return "admin/role-form";
    }

    @PostMapping("/roles/save")
    public String saveRole(@ModelAttribute("form") RoleForm form, Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            adminService.saveRole(form.getId(), form.getTipoRol(), form.getDescripcion(), form.isActivo());
            redirectAttributes.addFlashAttribute("success", "Rol guardado correctamente.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "admin/role-form";
        }
    }

    @PostMapping("/roles/{id}/deactivate")
    public String deactivateRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.deactivateRole(id);
            redirectAttributes.addFlashAttribute("success", "Rol desactivado.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/clients/{id}/update")
    public String updateClient(@PathVariable Long id, @RequestParam(required = false) String preferencias,
                               @RequestParam(required = false) String direccion,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.updateClient(id, preferencias, direccion);
            redirectAttributes.addFlashAttribute("success", "Datos del cliente actualizados.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping("/vehicles/new")
    public String newVehicle(Model model) {
        model.addAttribute("form", new VehicleForm());
        model.addAttribute("riders", adminService.riders());
        model.addAttribute("vehicleStates", java.util.List.of("Disponible", "En uso", "Mantenimiento"));
        return "admin/vehicle-form";
    }

    @GetMapping("/vehicles/{id}/edit")
    public String editVehicle(@PathVariable Long id, Model model) {
        var vehicle = adminService.vehicles().stream()
                .filter(item -> item.getId().equals(id))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("El vehículo no existe."));
        VehicleForm form = new VehicleForm();
        form.setId(vehicle.getId());
        form.setRiderId(vehicle.getRepartidor().getId());
        form.setPlaca(vehicle.getPlaca());
        form.setTipo(vehicle.getTipo());
        form.setMarca(vehicle.getMarca());
        form.setModelo(vehicle.getModelo());
        form.setEstado(vehicle.getEstado());
        model.addAttribute("form", form);
        model.addAttribute("riders", adminService.riders());
        model.addAttribute("vehicleStates", java.util.List.of("Disponible", "En uso", "Mantenimiento"));
        return "admin/vehicle-form";
    }

    @PostMapping("/vehicles/save")
    public String saveVehicle(@ModelAttribute("form") VehicleForm form, Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            adminService.saveVehicle(form.getId(), form.getRiderId(), form.getPlaca(),
                    form.getTipo(), form.getMarca(), form.getModelo(), form.getEstado());
            redirectAttributes.addFlashAttribute("success", "Vehículo guardado correctamente.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            model.addAttribute("riders", adminService.riders());
            model.addAttribute("vehicleStates", java.util.List.of("Disponible", "En uso", "Mantenimiento"));
            return "admin/vehicle-form";
        }
    }

    @PostMapping("/vehicles/{id}/delete")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteVehicle(id);
            redirectAttributes.addFlashAttribute("success", "Vehículo eliminado.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/restaurants/{id}/update")
    public String updateRestaurant(@PathVariable Long id, @RequestParam String nombre,
                                   @RequestParam(required = false) String telefono,
                                   @RequestParam(required = false) String horario,
                                   @RequestParam(defaultValue = "false") boolean estado,
                                   RedirectAttributes redirectAttributes) {
        try {
            adminService.updateRestaurant(id, nombre, telefono, horario, estado);
            redirectAttributes.addFlashAttribute("success", "Restaurante actualizado.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    private java.util.List<Role> activeRoles() {
        return adminService.roles().stream().filter(role -> role.isActivo()).toList();
    }

    public static class UserForm {
        private Long id;
        private Long roleId;
        @NotBlank @Size(max = 100)
        private String nombre;
        @NotBlank @Size(max = 100)
        private String apellido;
        @NotBlank @Email @Size(max = 150)
        private String correo;
        @Size(max = 30)
        private String telefono;
        @Size(max = 255)
        private String direccion;
        @Size(max = 100)
        private String contrasena;
        private boolean estado = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { this.apellido = apellido; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getDireccion() { return direccion; }
        public void setDireccion(String direccion) { this.direccion = direccion; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
        public boolean isEstado() { return estado; }
        public void setEstado(boolean estado) { this.estado = estado; }
    }

    public static class RoleForm {
        private Long id;
        private String tipoRol;
        private String descripcion;
        private boolean activo = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTipoRol() { return tipoRol; }
        public void setTipoRol(String tipoRol) { this.tipoRol = tipoRol; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
        public boolean isActivo() { return activo; }
        public void setActivo(boolean activo) { this.activo = activo; }
    }

    public static class VehicleForm {
        private Long id;
        private Long riderId;
        private String placa;
        private String tipo;
        private String marca;
        private String modelo;
        private String estado = "Disponible";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getRiderId() { return riderId; }
        public void setRiderId(Long riderId) { this.riderId = riderId; }
        public String getPlaca() { return placa; }
        public void setPlaca(String placa) { this.placa = placa; }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public String getMarca() { return marca; }
        public void setMarca(String marca) { this.marca = marca; }
        public String getModelo() { return modelo; }
        public void setModelo(String modelo) { this.modelo = modelo; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }
}
