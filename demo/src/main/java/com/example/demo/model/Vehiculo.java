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

@Entity
@Table(name = "vehiculo")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Vehiculo")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_Repartidor", nullable = false)
    private Repartidor repartidor;

    @Column(nullable = false, unique = true, length = 20)
    private String placa;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(length = 80)
    private String marca;

    @Column(length = 80)
    private String modelo;

    @Column(nullable = false, length = 30)
    private String estado = "Disponible";

    protected Vehiculo() {
    }

    public Vehiculo(Repartidor repartidor, String placa, String tipo, String marca, String modelo) {
        this.repartidor = repartidor;
        this.placa = placa;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
    }

    public Vehiculo(Repartidor repartidor, String placa, String tipo, String marca, String modelo, String estado) {
        this(repartidor, placa, tipo, marca, modelo);
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Repartidor getRepartidor() { return repartidor; }
    public String getPlaca() { return placa; }
    public String getTipo() { return tipo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getEstado() { return estado; }

    public void actualizar(Repartidor repartidor, String placa, String tipo,
                           String marca, String modelo, String estado) {
        this.repartidor = repartidor;
        this.placa = placa;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.estado = estado;
    }
}
