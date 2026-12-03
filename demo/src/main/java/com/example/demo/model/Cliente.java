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

@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Cliente")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Usuario", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "puntosAcumulados", nullable = false)
    private int puntosAcumulados;

    @Column(length = 255)
    private String preferencias;

    @Column(length = 255)
    private String direccion;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitud;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitud;

    protected Cliente() {
    }

    public Cliente(Usuario usuario, String direccion) {
        this.usuario = usuario;
        this.direccion = direccion;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getDireccion() { return direccion; }
    public BigDecimal getLatitud() { return latitud; }
    public BigDecimal getLongitud() { return longitud; }
    public String getPreferencias() { return preferencias; }
    public int getPuntosAcumulados() { return puntosAcumulados; }

    public void actualizarCoordenadas(BigDecimal latitud, BigDecimal longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public void actualizarDatos(String preferencias, String direccion) {
        this.preferencias = preferencias;
        this.direccion = direccion;
    }

    public void actualizarDireccion(String direccion) {
        this.direccion = direccion;
    }
}
