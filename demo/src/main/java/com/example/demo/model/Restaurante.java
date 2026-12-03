package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "restaurante")
public class Restaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Restaurante")
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 30)
    private String telefono;

    @Column(length = 100)
    private String horario;

    @Column(length = 30)
    private String nit;

    @Column(length = 255)
    private String direccion;

    @Column(length = 100)
    private String categoria;

    @Column(nullable = false)
    private boolean estado = true;

    protected Restaurante() {
    }

    public Restaurante(String nombre, String telefono, String horario, boolean estado) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.horario = horario;
        this.estado = estado;
    }

    public Restaurante(String nombre, String telefono, String horario, boolean estado,
                       String nit, String direccion, String categoria) {
        this(nombre, telefono, horario, estado);
        this.nit = nit;
        this.direccion = direccion;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getHorario() { return horario; }
    public String getNit() { return nit; }
    public String getDireccion() { return direccion; }
    public String getCategoria() { return categoria; }
    public boolean isEstado() { return estado; }

    public void actualizar(String nombre, String telefono, String horario, boolean estado) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.horario = horario;
        this.estado = estado;
    }
}
