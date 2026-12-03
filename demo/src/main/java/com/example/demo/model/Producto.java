package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Producto")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Restaurante", nullable = false)
    private Restaurante restaurante;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private int stock;

    @Column(length = 255)
    private String imagen;

    @Column(nullable = false)
    private boolean estado = true;

    @Version
    private long version;

    protected Producto() {
    }

    public Producto(Restaurante restaurante, String nombre, String descripcion,
                    BigDecimal precio, int stock, boolean estado) {
        this.restaurante = restaurante;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Restaurante getRestaurante() { return restaurante; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagen() { return imagen; }
    public boolean isEstado() { return estado; }

    public void actualizar(Restaurante restaurante, String nombre, String descripcion,
                           BigDecimal precio, int stock, boolean estado) {
        this.restaurante = restaurante;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.estado = estado;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0 || stock < cantidad) {
            throw new IllegalArgumentException("La cantidad supera el stock disponible.");
        }
        stock -= cantidad;
    }
}
