package com.example.demo.controller;

import com.example.demo.service.AccountService;
import com.example.demo.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final AccountService accountService;
    private final OrderService orderService;

    public AccountController(AccountService accountService, OrderService orderService) {
        this.accountService = accountService;
        this.orderService = orderService;
    }

    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        var account = accountService.account(authentication.getName());
        ContactForm form = new ContactForm();
        form.setTelefono(account.user().getTelefono());
        if (account.client() != null) {
            form.setDireccion(account.client().getDireccion());
        }
        model.addAttribute("account", account);
        model.addAttribute("form", form);
        return "account/index";
    }

    @PostMapping("/account/contact")
    public String updateContact(Authentication authentication, @Valid @ModelAttribute("form") ContactForm form,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        try {
            if (bindingResult.hasErrors()) {
                throw new IllegalArgumentException("El teléfono debe tener 10 dígitos y la dirección no puede superar 255 caracteres.");
            }
            var account = accountService.account(authentication.getName());
            if (account.isCustomer()) {
                accountService.updateCustomerContact(authentication.getName(), form.getTelefono(), form.getDireccion());
            } else if (account.rider() != null) {
                accountService.updateRiderPhone(authentication.getName(), form.getTelefono());
            } else {
                throw new IllegalStateException("Este tipo de cuenta no puede editar estos datos.");
            }
            redirectAttributes.addFlashAttribute("success", "Tus datos fueron actualizados.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/account";
    }

    @GetMapping("/history")
    public String history(Authentication authentication, Model model) {
        boolean customer = hasRole(authentication, "ROLE_CLIENTE");
        boolean rider = hasRole(authentication, "ROLE_REPARTIDOR");
        boolean administrator = hasRole(authentication, "ROLE_ADMINISTRADOR");
        model.addAttribute("customer", customer);
        model.addAttribute("rider", rider);
        model.addAttribute("administrator", administrator);
        if (customer) {
            model.addAttribute("orders", accountService.allCustomerOrders(authentication.getName()));
        } else if (rider) {
            model.addAttribute("deliveries", accountService.allRiderDeliveries(authentication.getName()));
        } else {
            model.addAttribute("orders", java.util.List.of());
        }
        if (administrator) {
            model.addAttribute("orders", orderService.listOrders(authentication.getName(), true));
        }
        return "history/index";
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    public static class ContactForm {
        @Pattern(regexp = "^$|^[0-9]{10}$", message = "El teléfono debe tener 10 dígitos.")
        private String telefono;
        @Size(max = 255)
        private String direccion;

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getDireccion() { return direccion; }
        public void setDireccion(String direccion) { this.direccion = direccion; }
    }
}
