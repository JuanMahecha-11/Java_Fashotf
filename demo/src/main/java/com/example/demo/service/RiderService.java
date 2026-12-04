package com.example.demo.service;

import com.example.demo.model.Repartidor;
import com.example.demo.model.Role;
import com.example.demo.model.Usuario;
import com.example.demo.model.Vehiculo;
import com.example.demo.notification.WelcomeEmailEvent;
import com.example.demo.repository.EntregaRepository;
import com.example.demo.repository.RepartidorRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VehiculoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class RiderService {

    private static final Pattern PLATE_PATTERN = Pattern.compile("^[A-Za-z0-9-]{5,20}$");
    private static final Pattern DOCUMENT_PATTERN = Pattern.compile("^[A-Za-z0-9.-]{5,30}$");
    private static final Set<String> VEHICLE_TYPES = Set.of("Motocicleta", "Bicicleta", "Automóvil");

    private final RepartidorRepository repartidorRepository;
    private final RoleRepository roleRepository;
    private final UsuarioRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EntregaRepository entregaRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    public RiderService(RepartidorRepository repartidorRepository, RoleRepository roleRepository,
                        UsuarioRepository usuarioRepository, VehiculoRepository vehiculoRepository,
                        EntregaRepository entregaRepository, PasswordEncoder passwordEncoder,
                        ApplicationEventPublisher eventPublisher) {
        this.repartidorRepository = repartidorRepository;
        this.roleRepository = roleRepository;
        this.usuarioRepository = usuarioRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.entregaRepository = entregaRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void register(String nombreCompleto, String correo, String telefono,
                         String documentoIdentidad, String contrasena, String placa, String tipoVehiculo) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("Escribe tu nombre y apellido.");
        }
        String[] names = nombreCompleto.trim().split("\\s+", 2);
        if (names.length < 2 || names[0].length() > 100 || names[1].length() > 100) {
            throw new IllegalArgumentException("Escribe tu nombre y apellido.");
        }
        String normalizedDocument = documentoIdentidad == null ? "" : documentoIdentidad.trim().toUpperCase(Locale.ROOT);
        if (!DOCUMENT_PATTERN.matcher(normalizedDocument).matches()) {
            throw new IllegalArgumentException("Escribe un documento de identidad válido.");
        }
        if (repartidorRepository.existsByDocumentoIdentidadIgnoreCase(normalizedDocument)) {
            throw new IllegalArgumentException("Ese documento ya está registrado.");
        }
        if (contrasena == null || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar 72 bytes UTF-8.");
        }
        if (tipoVehiculo == null || !VEHICLE_TYPES.contains(tipoVehiculo)) {
            throw new IllegalArgumentException("Selecciona un tipo de vehículo válido.");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado.");
        }
        if (vehiculoRepository.existsByPlacaIgnoreCase(placa)) {
            throw new IllegalArgumentException("La placa ya está registrada.");
        }
        if (!PLATE_PATTERN.matcher(placa).matches()) {
            throw new IllegalArgumentException("Escribe una placa válida.");
        }
        Role role = roleRepository.findByTipoRol("Repartidor")
                .orElseThrow(() -> new IllegalStateException("El rol de repartidor no está configurado."));
        if (!role.isActivo()) {
            throw new IllegalStateException("El rol de repartidor no está activo.");
        }
        Usuario usuario = usuarioRepository.save(new Usuario(role, names[0], names[1],
                correo.trim().toLowerCase(Locale.ROOT), ColombianPhoneNumber.normalize(telefono),
                passwordEncoder.encode(contrasena), true));
        Repartidor repartidor = repartidorRepository.save(new Repartidor(usuario, normalizedDocument));
        vehiculoRepository.save(new Vehiculo(repartidor, placa.trim().toUpperCase(Locale.ROOT),
                tipoVehiculo.trim(), "", ""));
        eventPublisher.publishEvent(new WelcomeEmailEvent(usuario.getCorreo(), usuario.getNombre()));
    }

    @Transactional(readOnly = true)
    public Repartidor findByEmail(String email) {
        return repartidorRepository.findByUsuario_CorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("No existe el perfil de repartidor."));
    }

    @Transactional(readOnly = true)
    public List<com.example.demo.model.Entrega> assignedDeliveries(String email) {
        return entregaRepository.findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(email);
    }

    @Transactional(readOnly = true)
    public List<com.example.demo.model.Entrega> pendingDeliveries() {
        return entregaRepository.findPendingDeliveries();
    }

    @Transactional(readOnly = true)
    public com.example.demo.model.Entrega assignedDeliveryForOrder(String email, Long orderId) {
        var delivery = entregaRepository.findByPedido_Id(orderId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega no existe."));
        if (delivery.getRepartidor() == null
                || !delivery.getRepartidor().getUsuario().getCorreo().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Esta entrega no te fue asignada.");
        }
        return delivery;
    }

    @Transactional
    public void takeDelivery(String email, Long deliveryId) {
        Repartidor rider = findByEmail(email);
        if (!rider.isDisponible()) {
            throw new IllegalStateException("Finaliza tu entrega actual antes de aceptar otra.");
        }
        var delivery = entregaRepository.findByIdForUpdate(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega ya no existe."));
        if (delivery.getRepartidor() != null || !"Pendiente".equals(delivery.getEstadoEntrega())) {
            throw new IllegalStateException("Esta entrega ya fue asignada.");
        }
        delivery.asignar(rider);
        delivery.getPedido().cambiarEstado("En camino");
        rider.setDisponible(false);
    }

    @Transactional
    public void finishDelivery(String email, Long deliveryId) {
        var delivery = ownedDelivery(email, deliveryId);
        if (!"En camino".equals(delivery.getEstadoEntrega())) {
            throw new IllegalStateException("Solo puedes finalizar una entrega que esté en camino.");
        }
        delivery.finalizar();
        delivery.getPedido().cambiarEstado("Entregado");
        delivery.getRepartidor().setDisponible(true);
    }

    @Transactional
    public void updateLocation(String email, Long deliveryId, double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90
                || !Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Las coordenadas no son válidas.");
        }
        var delivery = ownedDelivery(email, deliveryId);
        if (!"En camino".equals(delivery.getEstadoEntrega())) {
            throw new IllegalStateException("Solo puedes compartir ubicación en una entrega activa.");
        }
        delivery.actualizarUbicacion(BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude));
    }

    private com.example.demo.model.Entrega ownedDelivery(String email, Long deliveryId) {
        var delivery = entregaRepository.findByIdForUpdate(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega ya no existe."));
        if (delivery.getRepartidor() == null
                || !delivery.getRepartidor().getUsuario().getCorreo().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Esta entrega no te fue asignada.");
        }
        return delivery;
    }
}
