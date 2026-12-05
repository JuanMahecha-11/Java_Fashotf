package com.example.demo;

import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebPagesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void publicPagesRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La comida que te")))
                .andExpect(content().string(containsString("Tu próximo paso empieza aquí")));
        mockMvc.perform(get("/menu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Catálogo Fashotf")));
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Iniciar sesión")))
                .andExpect(content().string(containsString("password-visibility.js")));
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Crea tu cuenta")));
        mockMvc.perform(get("/js/password-visibility.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("password-visibility-toggle")));
    }

    @Test
    void administratorCanOpenProductManagement() throws Exception {
        mockMvc.perform(get("/products").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Agregar producto")))
                .andExpect(content().string(containsString("Listado de productos")));
        mockMvc.perform(get("/products/import").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Carga masiva de productos")));
        mockMvc.perform(get("/restaurants").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Solicitudes pendientes")));
        mockMvc.perform(get("/admin/reports").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ingresos por restaurante")));
    }

    @Test
    void administratorCanOpenManagementPages() throws Exception {
        mockMvc.perform(get("/admin").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Administración")))
                .andExpect(content().string(containsString("Solicitudes de restaurantes")))
                .andExpect(content().string(containsString("Vehículos")));
        mockMvc.perform(get("/admin/users/new").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Crear usuario")))
                .andExpect(content().string(containsString("password-visibility.js")));
        mockMvc.perform(get("/admin/vehicles/new").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Agregar vehículo")));
    }

    @Test
    void customerCannotOpenProductManagement() throws Exception {
        mockMvc.perform(get("/products").with(user("cliente").roles("CLIENTE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/products/import").with(user("cliente").roles("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotOpenProtectedPages() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void customerOrderAndSupportPagesRenderTheirNewLayouts() throws Exception {
        mockMvc.perform(get("/orders/new").with(user("cliente").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("order-layout")))
                .andExpect(content().string(containsString("Arma tu pedido")))
                .andExpect(content().string(containsString("Resumen")));

        mockMvc.perform(get("/support").with(user("cliente").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("support-layout")))
                .andExpect(content().string(containsString("Ayuda y PQRS")))
                .andExpect(content().string(containsString("Crear una solicitud")));
    }

    @Test
    @Transactional
    void customerCanSubmitAnOrder() throws Exception {
        String email = "order-" + java.util.UUID.randomUUID() + "@example.test";
        registrationService.register("Ana Cliente", email, "3001234567", "Calle 10", "Cliente123");
        var product = productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(0).get(0);

        mockMvc.perform(post("/orders").with(user(email).roles("CLIENTE")).with(csrf())
                        .param("productId", product.getId().toString())
                        .param("cantidad", "1")
                        .param("metodoPago", "Efectivo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/orders/*"));
    }
}
