package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "entrega")
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Entrega")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Pedido", nullable = false, unique = true)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_Repartidor")
    private Repartidor repartidor;

    @Column(name = "fechaSalida")
    private LocalDateTime fechaSalida;

    @Column(name = "fechaEntrega")
    private LocalDateTime fechaEntrega;

    @Column(name = "estadoEntrega", nullable = false, length = 40)
    private String estadoEntrega = "Pendiente";

    @Column(name = "latitud_repartidor", precision = 10, scale = 8)
    private BigDecimal latitudRepartidor;

    @Column(name = "longitud_repartidor", precision = 11, scale = 8)
    private BigDecimal longitudRepartidor;

    @Column(name = "fecha_actualizacion_ubicacion")
    private LocalDateTime fechaActualizacionUbicacion;

    protected Entrega() {
    }

    public Entrega(Pedido pedido) {
        this.pedido = pedido;
    }

    public Long getId() { return id; }
    public String getEstadoEntrega() { return estadoEntrega; }
    public Pedido getPedido() { return pedido; }
    public Repartidor getRepartidor() { return repartidor; }
    public BigDecimal getLatitudRepartidor() { return latitudRepartidor; }
    public BigDecimal getLongitudRepartidor() { return longitudRepartidor; }
    public LocalDateTime getFechaActualizacionUbicacion() { return fechaActualizacionUbicacion; }

    public void actualizarEstado(String estado) {
        this.estadoEntrega = estado;
        if ("En camino".equals(estado) && fechaSalida == null) {
            fechaSalida = LocalDateTime.now();
        }
        if ("Entregado".equals(estado)) {
            fechaEntrega = LocalDateTime.now();
        }
    }

    public void asignar(Repartidor repartidor) {
        this.repartidor = repartidor;
        actualizarEstado("En camino");
    }

    public void finalizar() {
        actualizarEstado("Entregado");
    }

    public void actualizarUbicacion(BigDecimal latitud, BigDecimal longitud) {
        this.latitudRepartidor = latitud;
        this.longitudRepartidor = longitud;
        this.fechaActualizacionUbicacion = LocalDateTime.now();
    }
}
