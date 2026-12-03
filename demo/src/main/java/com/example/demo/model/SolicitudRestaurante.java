package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_restaurante")
public class SolicitudRestaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, unique = true, length = 30)
    private String nit;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false, length = 30)
    private String telefono;

    @Column(nullable = false, length = 255)
    private String direccion;

    @Column(nullable = false, length = 100)
    private String categoria;

    @Column(name = "contrasena_hash", nullable = false, length = 255)
    private String contrasenaHash;

    @Column(nullable = false, length = 30)
    private String estado = "Pendiente";

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    protected SolicitudRestaurante() {
    }

    public SolicitudRestaurante(String nombre, String nit, String correo, String telefono,
                               String direccion, String categoria, String contrasenaHash) {
        this.nombre = nombre;
        this.nit = nit;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.categoria = categoria;
        this.contrasenaHash = contrasenaHash;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNit() { return nit; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public String getCategoria() { return categoria; }
    public String getEstado() { return estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public String getContrasenaHash() { return contrasenaHash; }

    public void aprobar() {
        this.estado = "Aprobada";
    }

    public void rechazar() {
        this.estado = "Rechazada";
    }

    public void actualizarSolicitud(String nombre, String nit, String correo, String telefono,
                                    String direccion, String categoria, String contrasenaHash) {
        this.nombre = nombre;
        this.nit = nit;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.categoria = categoria;
        this.contrasenaHash = contrasenaHash;
        this.estado = "Pendiente";
        this.fechaSolicitud = LocalDateTime.now();
    }
}
