package com.example.demo.service;

import com.example.demo.model.Cliente;
import com.example.demo.model.Entrega;
import com.example.demo.model.Pedido;
import com.example.demo.model.Repartidor;
import com.example.demo.model.Usuario;
import com.example.demo.model.Vehiculo;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.EntregaRepository;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.RepartidorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private static final List<String> ACTIVE_STATES = List.of("Pendiente", "En preparación", "En camino");
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final RepartidorRepository repartidorRepository;
    private final EntregaRepository entregaRepository;
    private final VehiculoRepository vehiculoRepository;

    public AccountService(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository,
                          PedidoRepository pedidoRepository, RepartidorRepository repartidorRepository,
                          EntregaRepository entregaRepository, VehiculoRepository vehiculoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.repartidorRepository = repartidorRepository;
        this.entregaRepository = entregaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    @Transactional(readOnly = true)
    public AccountData account(String email) {
        Usuario user = usuarioRepository.findByCorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("No se encontró la cuenta iniciada."));
        Cliente client = clienteRepository.findByUsuario_CorreoIgnoreCase(email).orElse(null);
        Repartidor rider = repartidorRepository.findByUsuario_CorreoIgnoreCase(email).orElse(null);
        List<Pedido> recentOrders = client == null ? List.of()
                : pedidoRepository.findTop5ByCliente_Usuario_CorreoIgnoreCaseOrderByFechaPedidoDesc(email);
        List<Entrega> riderDeliveries = rider == null ? List.of()
                : entregaRepository.findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(email)
                .stream().limit(5).toList();
        List<Vehiculo> vehicles = rider == null ? List.of()
                : vehiculoRepository.findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(email);
        long orderCount = client == null ? 0 : pedidoRepository.countByCliente_Id(client.getId());
        return new AccountData(user, client, rider, vehicles, recentOrders, riderDeliveries, orderCount);
    }

    @Transactional
    public void updateCustomerContact(String email, String phone, String address) {
        validatePhone(phone);
        if (address == null || address.isBlank() || address.length() > 255) {
            throw new IllegalArgumentException("La dirección es obligatoria y no debe superar 255 caracteres.");
        }
        Cliente client = clienteRepository.findByUsuario_CorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("No se encontró el perfil de cliente."));
        client.getUsuario().actualizarTelefono(phone == null ? "" : phone.trim());
        client.actualizarDireccion(address.trim());
    }

    @Transactional
    public void updateRiderPhone(String email, String phone) {
        validatePhone(phone);
        Repartidor rider = repartidorRepository.findByUsuario_CorreoIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("No se encontró el perfil de repartidor."));
        rider.getUsuario().actualizarTelefono(phone == null ? "" : phone.trim());
    }

    @Transactional(readOnly = true)
    public List<Pedido> activeCustomerOrders(String email) {
        return pedidoRepository.findByCliente_Usuario_CorreoIgnoreCaseAndEstadoInOrderByFechaPedidoDesc(
                email, ACTIVE_STATES);
    }

    @Transactional(readOnly = true)
    public List<Entrega> activeRiderDeliveries(String email) {
        return entregaRepository.findByRepartidor_Usuario_CorreoIgnoreCaseAndEstadoEntregaInOrderByIdDesc(
                email, List.of("En camino"));
    }

    @Transactional(readOnly = true)
    public List<Pedido> allCustomerOrders(String email) {
        return pedidoRepository.findByCliente_Usuario_CorreoIgnoreCaseOrderByFechaPedidoDesc(email);
    }

    @Transactional(readOnly = true)
    public List<Entrega> allRiderDeliveries(String email) {
        return entregaRepository.findByRepartidor_Usuario_CorreoIgnoreCaseOrderByIdDesc(email);
    }

    private void validatePhone(String phone) {
        if (phone != null && !phone.isBlank() && !phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("El teléfono debe tener 10 dígitos.");
        }
    }

    public record AccountData(Usuario user, Cliente client, Repartidor rider, List<Vehiculo> vehicles,
                              List<Pedido> recentOrders, List<Entrega> recentDeliveries, long orderCount) {
        public boolean isCustomer() { return client != null; }
    }
}
