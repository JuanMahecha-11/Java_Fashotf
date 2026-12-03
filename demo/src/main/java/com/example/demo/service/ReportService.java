package com.example.demo.service;

import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public ReportService(PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Object[]> ordersByState() {
        return pedidoRepository.summarizeByState();
    }

    @Transactional(readOnly = true)
    public List<Object[]> usersByRole() {
        return usuarioRepository.summarizeByRole();
    }

    @Transactional(readOnly = true)
    public List<Object[]> revenueByRestaurant() {
        return pedidoRepository.summarizeRevenueByRestaurant();
    }
}
