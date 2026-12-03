package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Pago")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Pedido", nullable = false, unique = true)
    private Pedido pedido;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "metodoPago", nullable = false, length = 50)
    private String metodoPago;

    @Column(name = "fechaPago", nullable = false)
    private LocalDateTime fechaPago = LocalDateTime.now();

    @Column(name = "estadoPago", nullable = false, length = 40)
    private String estadoPago = "Pendiente";

    protected Pago() {
    }

    public Pago(Pedido pedido, BigDecimal monto, String metodoPago) {
        this.pedido = pedido;
        this.monto = monto;
        this.metodoPago = metodoPago;
    }

    public String getMetodoPago() { return metodoPago; }
    public String getEstadoPago() { return estadoPago; }
}
