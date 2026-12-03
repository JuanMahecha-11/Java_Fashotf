package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rol")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long id;

    @Column(name = "tipo_rol", nullable = false, unique = true, length = 50)
    private String tipoRol;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    protected Role() {
    }

    public Role(String tipoRol, boolean activo, String descripcion) {
        this.tipoRol = tipoRol;
        this.activo = activo;
        this.descripcion = descripcion;
    }

    public Long getId() { return id; }
    public String getTipoRol() { return tipoRol; }
    public boolean isActivo() { return activo; }
    public String getDescripcion() { return descripcion; }

    public void actualizar(String tipoRol, String descripcion, boolean activo) {
        this.tipoRol = tipoRol;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public void desactivar() {
        this.activo = false;
    }
}
