package com.example.demo.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Pedido")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Restaurante", nullable = false)
    private Restaurante restaurante;

    @Column(name = "fechaPedido", nullable = false)
    private LocalDateTime fechaPedido = LocalDateTime.now();

    @Column(nullable = false, length = 40)
    private String estado = "Pendiente";

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal impuestos = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Venta> detalles = new ArrayList<>();

    @OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private Pago pago;

    @OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private Entrega entrega;

    protected Pedido() {
    }

    public Pedido(Cliente cliente, Restaurante restaurante, BigDecimal subtotal, BigDecimal impuestos) {
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.subtotal = subtotal;
        this.impuestos = impuestos;
        this.total = subtotal.add(impuestos);
    }

    public void agregarDetalle(Venta detalle) {
        detalles.add(detalle);
        detalle.asociarPedido(this);
    }

    public void crearPago(String metodoPago) {
        pago = new Pago(this, total, metodoPago);
    }

    public void crearEntrega() {
        entrega = new Entrega(this);
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Restaurante getRestaurante() { return restaurante; }
    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public String getEstado() { return estado; }
    public Pago getPago() { return pago; }
    public Entrega getEntrega() { return entrega; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getImpuestos() { return impuestos; }
    public BigDecimal getTotal() { return total; }
    public List<Venta> getDetalles() { return detalles; }

    public void cambiarEstado(String estado) {
        this.estado = estado;
        if (entrega != null) {
            entrega.actualizarEstado(estado);
        }
    }
}
