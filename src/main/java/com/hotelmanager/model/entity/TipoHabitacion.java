package com.hotelmanager.model.entity;

import java.math.BigDecimal;

public class TipoHabitacion {

    private Long id;
    private String nombre;
    private Integer capacidad;
    private BigDecimal precioPorNoche;
    private String descripcion;

    public TipoHabitacion() {
    }

    public TipoHabitacion(String nombre, Integer capacidad,
                          BigDecimal precioPorNoche, String descripcion) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.precioPorNoche = precioPorNoche;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimal getPrecioPorNoche() {
        return precioPorNoche;
    }

    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}