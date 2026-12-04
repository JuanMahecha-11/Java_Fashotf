package com.example.demo;

import com.example.demo.model.Cliente;
import com.example.demo.model.Repartidor;
import com.example.demo.model.Role;
import com.example.demo.model.Usuario;
import com.example.demo.notification.WelcomeEmailEvent;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.PqrsRepository;
import com.example.demo.repository.RepartidorRepository;
import com.example.demo.repository.RestauranteRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.SolicitudRestauranteRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VehiculoRepository;
import com.example.demo.service.OrderService;
import com.example.demo.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@RecordApplicationEvents
class AccountPagesTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ApplicationEvents applicationEvents;
    @Autowired private RoleRepository roleRepository;
    @Autowired private SolicitudRestauranteRepository solicitudRestauranteRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private RepartidorRepository repartidorRepository;
    @Autowired private RestauranteRepository restauranteRepository;
    @Autowired private VehiculoRepository vehiculoRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private PqrsRepository pqrsRepository;
    @Autowired private OrderService orderService;
    @Autowired private RegistrationService registrationService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    void customerAccountShowsContactDetailsAndOrderActivity() throws Exception {
        String email = newEmail();
        Role role = roleRepository.findByTipoRol("Cliente").orElseThrow();
        Usuario user = usuarioRepository.save(new Usuario(role, "Ana", "Cliente", email,
                "3001234567", passwordEncoder.encode("password123"), true));
        clienteRepository.save(new Cliente(user, "Calle 10 # 20-30"));

        mockMvc.perform(get("/account").with(user(email).roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hola, Ana")))
                .andExpect(content().string(containsString(email)))
                .andExpect(content().string(containsString("Calle 10 # 20-30")))
                .andExpect(content().string(containsString("Mis pedidos")));
    }

    @Test
    void riderAccountShowsDeliveryProfile() throws Exception {
        String email = newEmail();
        Role role = roleRepository.findByTipoRol("Repartidor").orElseThrow();
        Usuario user = usuarioRepository.save(new Usuario(role, "Luis", "Repartidor", email,
                "3101234567", passwordEncoder.encode("password123"), true));
        repartidorRepository.save(new Repartidor(user));

        mockMvc.perform(get("/account").with(user(email).roles("REPARTIDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hola, Luis")))
                .andExpect(content().string(containsString("Entregas recientes")))
                .andExpect(content().string(containsString("3101234567")));
    }

    @Test
    void riderCanOpenDashboardAndCompleteDelivery() throws Exception {
        String email = newEmail();
        Role role = roleRepository.findByTipoRol("Repartidor").orElseThrow();
        Usuario riderUser = usuarioRepository.save(new Usuario(role, "Carlos", "Repartidor", email,
                "3101234567", passwordEncoder.encode("password123"), true));
        Repartidor rider = repartidorRepository.save(new Repartidor(riderUser));
        String customerEmail = newEmail();
        registrationService.register("Ana Cliente", customerEmail, "3001112233", "Calle 1", "password123");
        var product = productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(0).get(0);
        var order = orderService.placeOrder(customerEmail, product.getId(), 1, "Efectivo");
        Long deliveryId = order.getEntrega().getId();

        mockMvc.perform(get("/rider").with(user(email).roles("REPARTIDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tu centro de entregas")))
                .andExpect(content().string(containsString("Mis entregas")))
                .andExpect(content().string(containsString("Entregas disponibles")))
                .andExpect(content().string(containsString("Aceptar entrega")));

        mockMvc.perform(post("/rider/deliveries/{id}/take", deliveryId)
                        .with(user(email).roles("REPARTIDOR")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/rider"));
        org.assertj.core.api.Assertions.assertThat(order.getEstado()).isEqualTo("En camino");
        org.assertj.core.api.Assertions.assertThat(rider.isDisponible()).isFalse();

        mockMvc.perform(post("/rider/deliveries/{id}/location", deliveryId)
                        .with(user(email).roles("REPARTIDOR")).with(csrf())
                        .param("latitude", "4.7110")
                        .param("longitude", "-74.0721"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/rider"));
        org.assertj.core.api.Assertions.assertThat(order.getEntrega().getLatitudRepartidor())
                .isEqualByComparingTo("4.7110");

        mockMvc.perform(post("/rider/deliveries/{id}/finish", deliveryId)
                        .with(user(email).roles("REPARTIDOR")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/rider"));
        org.assertj.core.api.Assertions.assertThat(order.getEstado()).isEqualTo("Entregado");
        org.assertj.core.api.Assertions.assertThat(order.getEntrega().getEstadoEntrega()).isEqualTo("Entregado");
        org.assertj.core.api.Assertions.assertThat(rider.isDisponible()).isTrue();
    }

    @Test
    void accountPageWorksForRolesWithoutCustomerOrRiderProfiles() throws Exception {
        var roles = java.util.Map.of(
                "Administrador", "ADMINISTRADOR",
                "Restaurante", "RESTAURANTE");
        for (var entry : roles.entrySet()) {
            String email = newEmail();
            Role role = roleRepository.findByTipoRol(entry.getKey()).orElseThrow();
            usuarioRepository.save(new Usuario(role, "Usuario", entry.getKey(), email,
                    null, passwordEncoder.encode("password123"), true));

            mockMvc.perform(get("/account").with(user(email).roles(entry.getValue())))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Hola, Usuario")))
                    .andExpect(content().string(containsString(entry.getKey() + " Fashotf")));
        }
    }

    @Test
    void historyRendersForCustomersAndRiders() throws Exception {
        String customerEmail = newEmail();
        String riderEmail = newEmail();
        mockMvc.perform(get("/history").with(user(customerEmail).roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Historial de pedidos")))
                .andExpect(content().string(containsString("Tu próxima comida favorita te espera")));
        mockMvc.perform(get("/history").with(user(riderEmail).roles("REPARTIDOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Historial de entregas")))
                .andExpect(content().string(containsString("Todavía no tienes entregas")));
    }

    @Test
    void customerCanOpenTrackingAndUpdateSavedContactDetails() throws Exception {
        String email = newEmail();
        Role role = roleRepository.findByTipoRol("Cliente").orElseThrow();
        Usuario user = usuarioRepository.save(new Usuario(role, "Eva", "Cliente", email,
                "3001234567", passwordEncoder.encode("password123"), true));
        clienteRepository.save(new Cliente(user, "Dirección anterior"));

        mockMvc.perform(get("/tracking").with(user(email).roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tus pedidos activos")))
                .andExpect(content().string(containsString("No tienes pedidos en curso")));

        mockMvc.perform(post("/account/contact").with(user(email).roles("CLIENTE")).with(csrf())
                        .param("telefono", "3117654321")
                        .param("direccion", "Nueva dirección"))
                .andExpect(status().is3xxRedirection());

        Cliente saved = clienteRepository.findByUsuario_CorreoIgnoreCase(email).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(saved.getDireccion()).isEqualTo("Nueva dirección");
        org.assertj.core.api.Assertions.assertThat(saved.getUsuario().getTelefono()).isEqualTo("3117654321");
    }

    @Test
    void customerCanLogInWithEmailAndPassword() throws Exception {
        String email = newEmail();
        Role role = roleRepository.findByTipoRol("Cliente").orElseThrow();
        usuarioRepository.save(new Usuario(role, "Sofia", "Cliente", email,
                "3001234567", passwordEncoder.encode("Cliente123"), true));

        mockMvc.perform(post("/login").with(csrf())
                        .param("correo", email)
                        .param("contrasena", "Cliente123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(email).withRoles("CLIENTE"));
    }

    @Test
    void staleLoginFormReturnsToLoginWithHelpfulMessage() throws Exception {
        mockMvc.perform(post("/login")
                        .param("correo", "cliente@example.test")
                        .param("contrasena", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?csrfError"));

        mockMvc.perform(get("/login").param("csrfError", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El formulario de inicio de sesión venció.")));
    }

    @Test
    void staleRegistrationFormsReturnToTheirPageWithHelpfulMessage() throws Exception {
        var forms = java.util.Map.of(
                "/register", "register",
                "/register/rider", "rider/register",
                "/register/restaurant", "restaurants/register");

        for (var entry : forms.entrySet()) {
            mockMvc.perform(post(entry.getKey()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl(entry.getKey() + "?csrfError"));

            mockMvc.perform(get(entry.getKey()).param("csrfError", ""))
                    .andExpect(status().isOk())
                    .andExpect(view().name(entry.getValue()))
                    .andExpect(content().string(containsString("El formulario venció o expiró.")));
        }
    }

    @Test
    void registrationPersistsCustomerAndRiderProfiles() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cliente")))
                .andExpect(content().string(containsString("Repartidor")));
        mockMvc.perform(get("/register/rider"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Crea tu perfil de repartidor")))
                .andExpect(content().string(containsString("Documento de identidad")));
        mockMvc.perform(get("/register/restaurant"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Registra tu restaurante")))
                .andExpect(content().string(containsString("NIT o documento del negocio")));

        String customerEmail = newEmail();
        mockMvc.perform(post("/register").with(csrf())
                        .param("nombreCompleto", "Sofia Registrada")
                        .param("correo", customerEmail)
                        .param("telefono", "+57 (300) 555-1234")
                        .param("direccion", "Carrera 7 # 12-34")
                        .param("contrasena", "Cliente123")
                        .param("confirmacion", "Cliente123")
                        .param("terminos", "true"))
                .andExpect(status().is3xxRedirection());

        org.assertj.core.api.Assertions.assertThat(usuarioRepository.existsByCorreoIgnoreCase(customerEmail)).isTrue();
        org.assertj.core.api.Assertions.assertThat(usuarioRepository.findByCorreoIgnoreCase(customerEmail))
                .isPresent()
                .get()
                .extracting(Usuario::getTelefono)
                .isEqualTo("3005551234");
        org.assertj.core.api.Assertions.assertThat(clienteRepository.findByUsuario_CorreoIgnoreCase(customerEmail))
                .isPresent()
                .get()
                .extracting(Cliente::getDireccion)
                .isEqualTo("Carrera 7 # 12-34");

        String riderEmail = newEmail();
        mockMvc.perform(post("/register/rider").with(csrf())
                        .param("nombreCompleto", "Mario Repartidor")
                        .param("correo", riderEmail)
                        .param("telefono", "+57 300-555-4321")
                        .param("documentoIdentidad", "1234567890")
                        .param("contrasena", "Repartidor123")
                        .param("placa", "ABC1234")
                        .param("tipoVehiculo", "Motocicleta"))
                .andExpect(status().is3xxRedirection());

        org.assertj.core.api.Assertions.assertThat(usuarioRepository.existsByCorreoIgnoreCase(riderEmail)).isTrue();
        org.assertj.core.api.Assertions.assertThat(usuarioRepository.findByCorreoIgnoreCase(riderEmail))
                .isPresent()
                .get()
                .extracting(Usuario::getTelefono)
                .isEqualTo("3005554321");
        org.assertj.core.api.Assertions.assertThat(repartidorRepository.findByUsuario_CorreoIgnoreCase(riderEmail))
                .isPresent()
                .get()
                .extracting(Repartidor::getDocumentoIdentidad)
                .isEqualTo("1234567890");
        org.assertj.core.api.Assertions.assertThat(vehiculoRepository.findByPlacaIgnoreCase("ABC1234"))
                .isPresent();
        org.assertj.core.api.Assertions.assertThat(applicationEvents.stream(WelcomeEmailEvent.class)
                .map(WelcomeEmailEvent::email))
                .contains(customerEmail, riderEmail);
    }

    @Test
    void restaurantRequestStoresBusinessDetailsAndDisplaysValidationErrorsInline() throws Exception {
        String restaurantName = "Restaurante " + UUID.randomUUID().toString().substring(0, 8);
        String nit = UUID.randomUUID().toString().substring(0, 8);
        String email = newEmail();
        var request = post("/register/restaurant").with(csrf())
                .param("nombre", restaurantName)
                .param("nit", nit)
                .param("correo", email)
                .param("telefono", "6015551234")
                .param("direccion", "Calle 10 # 20-30")
                .param("categoria", "Pizza")
                .param("contrasena", "Restaurante123");
        mockMvc.perform(post("/register/restaurant").with(csrf())
                        .param("nombre", restaurantName)
                        .param("nit", nit)
                        .param("correo", email)
                        .param("telefono", "6015551234")
                        .param("direccion", "Calle 10 # 20-30")
                        .param("categoria", "Pizza")
                        .param("contrasena", "Restaurante123"))
                .andExpect(status().is3xxRedirection());

        org.assertj.core.api.Assertions.assertThat(solicitudRestauranteRepository.findAll().stream()
                .filter(application -> application.getNombre().equals(restaurantName))
                .findFirst())
                .isPresent()
                .get()
                .satisfies(application -> {
                    org.assertj.core.api.Assertions.assertThat(application.getNit()).isEqualTo(nit.toUpperCase(Locale.ROOT));
                    org.assertj.core.api.Assertions.assertThat(application.getCorreo()).isEqualTo(email);
                    org.assertj.core.api.Assertions.assertThat(application.getDireccion()).isEqualTo("Calle 10 # 20-30");
                    org.assertj.core.api.Assertions.assertThat(application.getCategoria()).isEqualTo("Pizza");
                    org.assertj.core.api.Assertions.assertThat(application.getEstado()).isEqualTo("Pendiente");
                });
        String encodedPassword = jdbcTemplate.queryForObject(
                "select contrasena_hash from solicitud_restaurante where nit = ?", String.class,
                nit.toUpperCase(Locale.ROOT));
        org.assertj.core.api.Assertions.assertThat(encodedPassword)
                .isNotEqualTo("Restaurante123");
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches("Restaurante123", encodedPassword))
                .isTrue();
        org.assertj.core.api.Assertions.assertThat(applicationEvents.stream(WelcomeEmailEvent.class)
                .map(WelcomeEmailEvent::email))
                .doesNotContain(email);

        mockMvc.perform(request.param("telefono", "no-es-telefono"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Escribe un teléfono de contacto válido.")));
        org.assertj.core.api.Assertions.assertThat(solicitudRestauranteRepository.count()).isEqualTo(1);
    }

    @Test
    void administratorApprovalCreatesActiveRestaurantAccountAndAllowsSubmittedLogin() throws Exception {
        String restaurantName = "Aprobacion " + UUID.randomUUID().toString().substring(0, 8);
        String nit = UUID.randomUUID().toString().substring(0, 12);
        String email = newEmail();
        mockMvc.perform(post("/register/restaurant").with(csrf())
                        .param("nombre", restaurantName)
                        .param("nit", nit)
                        .param("correo", email)
                        .param("telefono", "6015551234")
                        .param("direccion", "Calle 10 # 20-30")
                        .param("categoria", "Comida rápida")
                        .param("contrasena", "Restaurante123"))
                .andExpect(status().is3xxRedirection());

        var request = solicitudRestauranteRepository.findByCorreoIgnoreCase(email).orElseThrow();
        mockMvc.perform(get("/admin").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(restaurantName)))
                .andExpect(content().string(containsString("Aprobar y habilitar acceso")));

        mockMvc.perform(post("/admin/restaurant-requests/{id}/approve", request.getId())
                        .with(user("admin").roles("ADMINISTRADOR")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
        org.assertj.core.api.Assertions.assertThat(applicationEvents.stream(WelcomeEmailEvent.class)
                .map(WelcomeEmailEvent::email))
                .contains(email);

        org.assertj.core.api.Assertions.assertThat(request.getEstado()).isEqualTo("Aprobada");
        Usuario restaurantUser = usuarioRepository.findByCorreoIgnoreCase(email).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(restaurantUser.getRol().getTipoRol()).isEqualTo("Restaurante");
        org.assertj.core.api.Assertions.assertThat(restaurantUser.isEstado()).isTrue();
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches(
                "Restaurante123", restaurantUser.getContrasena())).isTrue();
        org.assertj.core.api.Assertions.assertThat(restauranteRepository.findAll().stream()
                .filter(restaurant -> restaurant.getNombre().equals(restaurantName) && restaurant.isEstado()))
                .hasSize(1);
        var activeRestaurant = restauranteRepository.findAll().stream()
                .filter(restaurant -> restaurant.getNombre().equals(restaurantName))
                .findFirst().orElseThrow();
        org.assertj.core.api.Assertions.assertThat(activeRestaurant.getNit()).isEqualTo(nit.toUpperCase(Locale.ROOT));
        org.assertj.core.api.Assertions.assertThat(activeRestaurant.getDireccion()).isEqualTo("Calle 10 # 20-30");
        org.assertj.core.api.Assertions.assertThat(activeRestaurant.getCategoria()).isEqualTo("Comida rápida");

        mockMvc.perform(post("/login").with(csrf())
                        .param("correo", email)
                        .param("contrasena", "Restaurante123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(email).withRoles("RESTAURANTE"));

        mockMvc.perform(post("/admin/restaurant-requests/{id}/approve", request.getId())
                        .with(user("admin").roles("ADMINISTRADOR")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.assertj.core.api.Assertions.assertThat(restauranteRepository.findAll().stream()
                .filter(restaurant -> restaurant.getNombre().equals(restaurantName)))
                .hasSize(1);
    }

    @Test
    void restaurantApprovalActionsAreAdministratorOnly() throws Exception {
        String email = newEmail();
        String nit = UUID.randomUUID().toString().substring(0, 12);
        mockMvc.perform(post("/register/restaurant").with(csrf())
                        .param("nombre", "Restaurante restringido")
                        .param("nit", nit)
                        .param("correo", email)
                        .param("telefono", "6015551234")
                        .param("direccion", "Calle 10")
                        .param("categoria", "Pizza")
                        .param("contrasena", "Restaurante123"))
                .andExpect(status().is3xxRedirection());
        var request = solicitudRestauranteRepository.findByCorreoIgnoreCase(email).orElseThrow();

        mockMvc.perform(post("/admin/restaurant-requests/{id}/approve", request.getId())
                        .with(user("cliente").roles("CLIENTE")).with(csrf()))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThat(request.getEstado()).isEqualTo("Pendiente");
        org.assertj.core.api.Assertions.assertThat(usuarioRepository.existsByCorreoIgnoreCase(email)).isFalse();
    }

    @Test
    void rejectedRestaurantRequestCanBeResubmittedWithoutCreatingDuplicateRows() throws Exception {
        String email = newEmail();
        String nit = UUID.randomUUID().toString().substring(0, 12);
        mockMvc.perform(post("/register/restaurant").with(csrf())
                        .param("nombre", "Restaurante reintentable")
                        .param("nit", nit)
                        .param("correo", email)
                        .param("telefono", "6015551234")
                        .param("direccion", "Calle 10")
                        .param("categoria", "Pizza")
                        .param("contrasena", "Restaurante123"))
                .andExpect(status().is3xxRedirection());
        var request = solicitudRestauranteRepository.findByCorreoIgnoreCase(email).orElseThrow();

        mockMvc.perform(post("/admin/restaurant-requests/{id}/reject", request.getId())
                        .with(user("admin").roles("ADMINISTRADOR")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.assertj.core.api.Assertions.assertThat(request.getEstado()).isEqualTo("Rechazada");

        mockMvc.perform(post("/register/restaurant").with(csrf())
                        .param("nombre", "Restaurante reintentable actualizado")
                        .param("nit", nit)
                        .param("correo", email)
                        .param("telefono", "6015551234")
                        .param("direccion", "Calle 10")
                        .param("categoria", "Pizza")
                        .param("contrasena", "Restaurante456"))
                .andExpect(status().is3xxRedirection());

        org.assertj.core.api.Assertions.assertThat(solicitudRestauranteRepository.count()).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(request.getEstado()).isEqualTo("Pendiente");
        org.assertj.core.api.Assertions.assertThat(request.getNombre())
                .isEqualTo("Restaurante reintentable actualizado");
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches(
                "Restaurante456", request.getContrasenaHash())).isTrue();
    }

    @Test
    void customerRiderAndRestaurantCanSubmitPqrsAndAdministratorSeesEveryRequest() throws Exception {
        var roles = java.util.Map.of(
                "Cliente", "CLIENTE",
                "Repartidor", "REPARTIDOR",
                "Restaurante", "RESTAURANTE",
                "Administrador", "ADMINISTRADOR");
        var submittedDescriptions = new java.util.ArrayList<String>();
        for (var entry : roles.entrySet()) {
            String email = newEmail();
            String description = "Solicitud de " + entry.getKey() + " " + UUID.randomUUID();
            Role role = roleRepository.findByTipoRol(entry.getKey()).orElseThrow();
            usuarioRepository.save(new Usuario(role, "Usuario", entry.getKey(), email,
                    null, passwordEncoder.encode("password123"), true));

            mockMvc.perform(post("/support").with(user(email).roles(entry.getValue())).with(csrf())
                            .param("tipo", "Queja")
                            .param("descripcion", description))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/support"));
            submittedDescriptions.add(description);
        }

        org.assertj.core.api.Assertions.assertThat(pqrsRepository.count()).isEqualTo(4);
        var adminEmail = newEmail();
        mockMvc.perform(get("/support").with(user(adminEmail).roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Solicitudes recibidas")))
                .andExpect(content().string(containsString("Crear una solicitud")))
                .andExpect(content().string(containsString("Usuario")))
                .andExpect(content().string(containsString("Queja")))
                .andExpect(content().string(containsString(submittedDescriptions.get(0))))
                .andExpect(content().string(containsString(submittedDescriptions.get(1))))
                .andExpect(content().string(containsString(submittedDescriptions.get(2))));
    }

    private String newEmail() {
        return "account-" + UUID.randomUUID().toString().toLowerCase(Locale.ROOT) + "@example.test";
    }
}
