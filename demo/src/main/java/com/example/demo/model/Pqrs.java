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

import java.time.LocalDateTime;

@Entity
@Table(name = "pqrs")
public class Pqrs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Reclamo")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fechaReclamo", nullable = false)
    private LocalDateTime fechaReclamo = LocalDateTime.now();

    @Column(nullable = false, length = 40)
    private String estado = "Pendiente";

    @Column(name = "tipoReclamo", nullable = false, length = 50)
    private String tipoReclamo;

    @Column(columnDefinition = "TEXT")
    private String respuesta;

    protected Pqrs() {
    }

    public Pqrs(Usuario usuario, String descripcion, String tipoReclamo) {
        this.usuario = usuario;
        this.descripcion = descripcion;
        this.tipoReclamo = tipoReclamo;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFechaReclamo() { return fechaReclamo; }
    public String getEstado() { return estado; }
    public String getTipoReclamo() { return tipoReclamo; }
    public String getRespuesta() { return respuesta; }

    public void responder(String respuesta) {
        this.respuesta = respuesta;
        this.estado = "Resuelto";
    }
}
