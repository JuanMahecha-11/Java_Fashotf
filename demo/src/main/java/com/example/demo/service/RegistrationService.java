package com.example.demo.service;

import com.example.demo.model.Cliente;
import com.example.demo.model.Role;
import com.example.demo.model.Usuario;
import com.example.demo.notification.WelcomeEmailEvent;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    public RegistrationService(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository,
                               RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                               ApplicationEventPublisher eventPublisher) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void register(String nombreCompleto, String correo, String telefono,
                         String direccion, String contrasena) {
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado.");
        }
        String[] nombres = nombreCompleto.trim().split("\\s+", 2);
        if (nombres.length < 2 || nombres[0].length() > 100 || nombres[1].length() > 100) {
            throw new IllegalArgumentException("Escribe tu nombre y apellido.");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar 72 bytes UTF-8.");
        }
        Role rolCliente = roleRepository.findByTipoRol("Cliente")
                .orElseThrow(() -> new IllegalStateException("El rol de cliente no está configurado."));
        if (!rolCliente.isActivo()) {
            throw new IllegalStateException("El rol de cliente no está activo.");
        }
        Usuario usuario = usuarioRepository.save(new Usuario(rolCliente, nombres[0], nombres[1],
                correo.trim().toLowerCase(Locale.ROOT), ColombianPhoneNumber.normalize(telefono),
                passwordEncoder.encode(contrasena), true));
        clienteRepository.save(new Cliente(usuario, direccion.trim()));
        eventPublisher.publishEvent(new WelcomeEmailEvent(usuario.getCorreo(), usuario.getNombre()));
    }
}
