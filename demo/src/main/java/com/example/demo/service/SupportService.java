package com.example.demo.service;

import com.example.demo.model.Calificacion;
import com.example.demo.model.Pqrs;
import com.example.demo.repository.CalificacionRepository;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.PqrsRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class SupportService {

    private static final Set<String> CLAIM_TYPES = Set.of("Petición", "Queja", "Reclamo", "Sugerencia");
    private final PqrsRepository pqrsRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final CalificacionRepository calificacionRepository;
    private final PedidoRepository pedidoRepository;

    public SupportService(PqrsRepository pqrsRepository, UsuarioRepository usuarioRepository,
                         ClienteRepository clienteRepository, CalificacionRepository calificacionRepository,
                         PedidoRepository pedidoRepository) {
        this.pqrsRepository = pqrsRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.calificacionRepository = calificacionRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<Pqrs> claims(String email, boolean administrator) {
        return administrator ? pqrsRepository.findAllByOrderByFechaReclamoDesc()
                : pqrsRepository.findByUsuario_CorreoIgnoreCaseOrderByFechaReclamoDesc(email);
    }

    @Transactional
    public void submitClaim(String email, String type, String description) {
        if (!CLAIM_TYPES.contains(type)) {
            throw new IllegalArgumentException("Selecciona un tipo de solicitud válido.");
        }
        if (description == null || description.isBlank() || description.length() > 2000) {
            throw new IllegalArgumentException("La descripción debe tener entre 1 y 2000 caracteres.");
        }
        var user = usuarioRepository.findByCorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("La cuenta ya no existe."));
        pqrsRepository.save(new Pqrs(user, description.trim(), type));
    }

    @Transactional
    public void respond(Long id, String answer) {
        if (answer == null || answer.isBlank() || answer.length() > 2000) {
            throw new IllegalArgumentException("La respuesta es obligatoria y no debe exceder 2000 caracteres.");
        }
        pqrsRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("La solicitud no existe."))
                .responder(answer.trim());
    }

    @Transactional
    public void deleteClaim(Long id) {
        pqrsRepository.delete(pqrsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud no existe.")));
    }

    @Transactional
    public void rateDeliveredOrder(String email, Long orderId, int score, String comment) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 5.");
        }
        if (comment != null && comment.length() > 500) {
            throw new IllegalArgumentException("El comentario no debe superar 500 caracteres.");
        }
        var order = pedidoRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe."));
        if (!order.getCliente().getUsuario().getCorreo().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("No puedes calificar el pedido de otra persona.");
        }
        if (!"Entregado".equals(order.getEstado())) {
            throw new IllegalStateException("Solo puedes calificar pedidos entregados.");
        }
        var client = clienteRepository.findByUsuario_CorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("La cuenta no tiene un perfil de cliente."));
        calificacionRepository.save(new Calificacion(client, score, comment == null ? "" : comment.trim()));
    }

    @Transactional(readOnly = true)
    public List<Calificacion> ratings() {
        return calificacionRepository.findAllByOrderByFechaDesc();
    }
}
