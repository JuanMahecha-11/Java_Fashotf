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
@Table(name = "repartidor")
public class Repartidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Repartidor")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Usuario", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "documento_identidad", unique = true, length = 30)
    private String documentoIdentidad;

    @Column(nullable = false)
    private boolean disponible = true;

    @Column(name = "calificacionPromedio", nullable = false, precision = 3, scale = 2)
    private BigDecimal calificacionPromedio = BigDecimal.ZERO;

    protected Repartidor() {
    }

    public Repartidor(Usuario usuario) {
        this.usuario = usuario;
    }

    public Repartidor(Usuario usuario, String documentoIdentidad) {
        this.usuario = usuario;
        this.documentoIdentidad = documentoIdentidad;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public boolean isDisponible() { return disponible; }
    public BigDecimal getCalificacionPromedio() { return calificacionPromedio; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
