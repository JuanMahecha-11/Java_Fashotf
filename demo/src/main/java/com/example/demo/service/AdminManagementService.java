package com.example.demo.service;

import com.example.demo.model.Cliente;
import com.example.demo.model.Repartidor;
import com.example.demo.model.Restaurante;
import com.example.demo.model.Role;
import com.example.demo.model.SolicitudRestaurante;
import com.example.demo.model.Usuario;
import com.example.demo.model.Vehiculo;
import com.example.demo.notification.WelcomeEmailEvent;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.RepartidorRepository;
import com.example.demo.repository.RestauranteRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.SolicitudRestauranteRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VehiculoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class AdminManagementService {

    private static final Set<String> VEHICLE_STATES = Set.of("Disponible", "En uso", "Mantenimiento");
    private static final Set<String> SYSTEM_ROLES = Set.of("Administrador", "Cliente", "Repartidor", "Restaurante");
    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final ClienteRepository clienteRepository;
    private final RepartidorRepository repartidorRepository;
    private final VehiculoRepository vehiculoRepository;
    private final RestauranteRepository restauranteRepository;
    private final SolicitudRestauranteRepository solicitudRestauranteRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    public AdminManagementService(UsuarioRepository usuarioRepository, RoleRepository roleRepository,
                                  ClienteRepository clienteRepository,
                                  RepartidorRepository repartidorRepository,
                                  VehiculoRepository vehiculoRepository,
                                  RestauranteRepository restauranteRepository,
                                  SolicitudRestauranteRepository solicitudRestauranteRepository,
                                  PasswordEncoder passwordEncoder,
                                  ApplicationEventPublisher eventPublisher) {
        this.usuarioRepository = usuarioRepository;
        this.roleRepository = roleRepository;
        this.clienteRepository = clienteRepository;
        this.repartidorRepository = repartidorRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.restauranteRepository = restauranteRepository;
        this.solicitudRestauranteRepository = solicitudRestauranteRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<Usuario> users() { return usuarioRepository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public Usuario user(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
    }

    @Transactional
    public void saveUser(Long id, Long roleId, String name, String surname, String email,
                         String phone, String address, String rawPassword, boolean active) {
        validateText(name, "El nombre es obligatorio.", 100);
        validateText(surname, "El apellido es obligatorio.", 100);
        validateText(email, "El correo es obligatorio.", 150);
        if (!email.contains("@") || email.contains(" ")) {
            throw new IllegalArgumentException("Escribe un correo válido.");
        }
        Role role = roleRepository.findById(roleId)
                .filter(candidate -> candidate.isActivo())
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un rol activo."));
        if (id == null && (rawPassword == null || rawPassword.length() < 8)) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (phone != null && phone.length() > 30) {
            throw new IllegalArgumentException("El teléfono no debe superar 30 caracteres.");
        }
        if (rawPassword != null && !rawPassword.isBlank()
                && rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña supera el máximo seguro de 72 bytes UTF-8.");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        boolean duplicate = id == null
                ? usuarioRepository.existsByCorreoIgnoreCase(normalizedEmail)
                : usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(normalizedEmail, id);
        if (duplicate) {
            throw new IllegalArgumentException("Ese correo ya está registrado.");
        }
        String encodedPassword = rawPassword == null || rawPassword.isBlank()
                ? null : passwordEncoder.encode(rawPassword);
        if (id == null) {
            validateProfileAddress(role, address);
            Usuario created = usuarioRepository.save(new Usuario(role, name.trim(), surname.trim(), normalizedEmail,
                    phone == null ? "" : phone.trim(), encodedPassword, active));
            createProfileIfRequired(role, created, address);
        } else {
            Usuario user = user(id);
            validateProfileAddress(role, address);
            if (!user.getRol().getId().equals(role.getId())
                    && (clienteRepository.findByUsuario_Id(id).isPresent()
                    || repartidorRepository.findByUsuario_Id(id).isPresent())) {
                throw new IllegalArgumentException("No se puede cambiar el rol de una cuenta que ya tiene perfil de cliente o repartidor.");
            }
            if (!role.getId().equals(user.getRol().getId())
                    && ("Cliente".equalsIgnoreCase(role.getTipoRol())
                    || "Repartidor".equalsIgnoreCase(role.getTipoRol()))) {
                throw new IllegalArgumentException("No se puede convertir una cuenta existente en cliente o repartidor; crea una cuenta nueva.");
            }
            user.actualizar(role, name.trim(), surname.trim(), normalizedEmail,
                    phone == null ? "" : phone.trim(), active, encodedPassword);
            clienteRepository.findByUsuario_Id(id).ifPresent(client ->
                    client.actualizarDatos(client.getPreferencias(), address));
        }
    }

    @Transactional
    public void setUserActive(Long id, boolean active) {
        Usuario user = user(id);
        user.actualizar(user.getRol(), user.getNombre(), user.getApellido(),
                user.getCorreo(), user.getTelefono(), active, null);
    }

    @Transactional(readOnly = true)
    public List<Role> roles() { return roleRepository.findAllByOrderByIdAsc(); }

    @Transactional(readOnly = true)
    public Role role(Long id) {
        return roleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("El rol no existe."));
    }

    @Transactional
    public void saveRole(Long id, String name, String description, boolean active) {
        validateText(name, "El nombre del rol es obligatorio.", 50);
        String normalizedName = name.trim();
        boolean duplicate = roleRepository.findAllByOrderByIdAsc().stream()
                .anyMatch(role -> role.getTipoRol().equalsIgnoreCase(normalizedName)
                        && !role.getId().equals(id));
        if (duplicate) {
            throw new IllegalArgumentException("Ese rol ya está registrado.");
        }
        if (description != null && description.length() > 2000) {
            throw new IllegalArgumentException("La descripción del rol no debe superar 2000 caracteres.");
        }
        if (id == null) {
            roleRepository.save(new Role(normalizedName, active, description));
        } else {
            Role existingRole = role(id);
            if (SYSTEM_ROLES.stream().anyMatch(systemRole -> systemRole.equalsIgnoreCase(existingRole.getTipoRol()))
                    && (!existingRole.getTipoRol().equals(normalizedName) || !active)) {
                throw new IllegalArgumentException("No se puede renombrar o desactivar un rol del sistema.");
            }
            if (usuarioRepository.countByRol_Id(id) > 0
                    && (!existingRole.getTipoRol().equals(normalizedName) || !active)) {
                throw new IllegalArgumentException("No se puede renombrar o desactivar un rol con usuarios asociados.");
            }
            existingRole.actualizar(normalizedName, description, active);
        }
    }

    @Transactional
    public void deactivateRole(Long id) {
        Role role = role(id);
        if (SYSTEM_ROLES.stream().anyMatch(systemRole -> systemRole.equalsIgnoreCase(role.getTipoRol()))) {
            throw new IllegalArgumentException("No se puede desactivar un rol del sistema.");
        }
        if (usuarioRepository.countByRol_Id(id) > 0) {
            throw new IllegalArgumentException("No se puede desactivar un rol que tiene usuarios asociados.");
        }
        role.desactivar();
    }

    @Transactional(readOnly = true)
    public List<Cliente> clients() { return clienteRepository.findAllByOrderByIdDesc(); }

    @Transactional
    public void updateClient(Long id, String preferences, String address) {
        Cliente client = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El cliente no existe."));
        if (preferences != null && preferences.length() > 255) {
            throw new IllegalArgumentException("Las preferencias no deben superar 255 caracteres.");
        }
        if (address != null && address.length() > 255) {
            throw new IllegalArgumentException("La dirección no debe superar 255 caracteres.");
        }
        client.actualizarDatos(preferences, address);
    }

    @Transactional(readOnly = true)
    public List<Repartidor> riders() { return repartidorRepository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Vehiculo> vehicles() { return vehiculoRepository.findAllByOrderByIdDesc(); }

    @Transactional
    public void saveVehicle(Long id, Long riderId, String plate, String type,
                            String brand, String model, String status) {
        validateText(plate, "La placa es obligatoria.", 20);
        validateText(type, "El tipo de vehículo es obligatorio.", 50);
        if ((brand != null && brand.length() > 80) || (model != null && model.length() > 80)) {
            throw new IllegalArgumentException("La marca o el modelo supera 80 caracteres.");
        }
        String normalizedPlate = plate.trim().toUpperCase(Locale.ROOT);
        boolean duplicate = id == null ? vehiculoRepository.existsByPlacaIgnoreCase(normalizedPlate)
                : vehiculoRepository.existsByPlacaIgnoreCaseAndIdNot(normalizedPlate, id);
        if (duplicate) {
            throw new IllegalArgumentException("La placa ya está registrada.");
        }
        if (status == null || !VEHICLE_STATES.contains(status)) {
            throw new IllegalArgumentException("Selecciona un estado de vehículo válido.");
        }
        Repartidor rider = repartidorRepository.findById(riderId)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un repartidor válido."));
        if (id == null) {
            vehiculoRepository.save(new Vehiculo(rider, normalizedPlate, type.trim(), brand, model, status));
        } else {
            Vehiculo vehicle = vehiculoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("El vehículo no existe."));
            vehicle.actualizar(rider, normalizedPlate, type.trim(), brand, model, status);
        }
    }

    @Transactional
    public void deleteVehicle(Long id) {
        Vehiculo vehicle = vehiculoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El vehículo no existe."));
        vehiculoRepository.delete(vehicle);
    }

    @Transactional
    public void updateRestaurant(Long id, String name, String phone, String schedule, boolean active) {
        validateText(name, "El nombre del restaurante es obligatorio.", 150);
        if ((phone != null && phone.length() > 30) || (schedule != null && schedule.length() > 100)) {
            throw new IllegalArgumentException("El teléfono o el horario supera el máximo permitido.");
        }
        var restaurant = restauranteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El restaurante no existe."));
        restaurant.actualizar(name.trim(), phone, schedule, active);
    }

    @Transactional(readOnly = true)
    public List<com.example.demo.model.Restaurante> restaurants() {
        return restauranteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<SolicitudRestaurante> pendingRestaurantRequests() {
        return solicitudRestauranteRepository.findByEstadoOrderByFechaSolicitudAsc("Pendiente");
    }

    @Transactional
    public void approveRestaurantRequest(Long id) {
        SolicitudRestaurante request = solicitudRestauranteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud de restaurante no existe."));
        if (!"Pendiente".equals(request.getEstado())) {
            throw new IllegalArgumentException("Esta solicitud ya fue revisada.");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(request.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo ya pertenece a otra cuenta. Libera ese correo antes de aprobar la solicitud.");
        }
        Role restaurantRole = roleRepository.findByTipoRol("Restaurante")
                .filter(Role::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("El rol Restaurante no está disponible."));

        String[] accountName = splitAccountName(request.getNombre());
        usuarioRepository.save(new Usuario(restaurantRole, accountName[0], accountName[1],
                request.getCorreo(), request.getTelefono(), request.getContrasenaHash(), true));
        restauranteRepository.save(new Restaurante(request.getNombre(), request.getTelefono(),
                "Horario por definir", true, request.getNit(), request.getDireccion(), request.getCategoria()));
        request.aprobar();
        eventPublisher.publishEvent(new WelcomeEmailEvent(request.getCorreo(), request.getNombre()));
    }

    @Transactional
    public void rejectRestaurantRequest(Long id) {
        SolicitudRestaurante request = solicitudRestauranteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud de restaurante no existe."));
        if (!"Pendiente".equals(request.getEstado())) {
            throw new IllegalArgumentException("Esta solicitud ya fue revisada.");
        }
        request.rechazar();
    }

    private void createProfileIfRequired(Role role, Usuario user, String address) {
        if ("Cliente".equalsIgnoreCase(role.getTipoRol())) {
            clienteRepository.save(new Cliente(user, address));
        } else if ("Repartidor".equalsIgnoreCase(role.getTipoRol())) {
            repartidorRepository.save(new Repartidor(user));
        }
    }

    private void validateProfileAddress(Role role, String address) {
        if ("Cliente".equalsIgnoreCase(role.getTipoRol())
                && (address == null || address.isBlank() || address.length() > 255)) {
            throw new IllegalArgumentException("La dirección del cliente es obligatoria y no debe superar 255 caracteres.");
        }
    }

    private void validateText(String value, String message, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(message);
        }
    }

    private String[] splitAccountName(String restaurantName) {
        if (restaurantName.length() <= 100) {
            return new String[]{restaurantName, "Restaurante"};
        }
        int splitAt = restaurantName.lastIndexOf(' ', 100);
        if (splitAt <= 0) {
            splitAt = 100;
            return new String[]{restaurantName.substring(0, splitAt), restaurantName.substring(splitAt)};
        }
        return new String[]{restaurantName.substring(0, splitAt),
                restaurantName.substring(splitAt + 1)};
    }
}
