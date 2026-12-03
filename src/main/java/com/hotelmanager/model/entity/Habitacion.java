package com.hotelmanager.model.entity;

import com.hotelmanager.model.enums.EstadoHabitacion;

public class Habitacion {

    private Long id;
    private Integer numero;
    private Integer piso;
    private Long tipoId;
    private EstadoHabitacion estado;

    public Habitacion() {
    }

    public Habitacion(Integer numero, Integer piso, Long tipoId,
                      EstadoHabitacion estado) {
        this.numero = numero;
        this.piso = piso;
        this.tipoId = tipoId;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public Integer getPiso() {
        return piso;
    }

    public void setPiso(Integer piso) {
        this.piso = piso;
    }

    public Long getTipoId() {
        return tipoId;
    }

    public void setTipoId(Long tipoId) {
        this.tipoId = tipoId;
    }

    public EstadoHabitacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoHabitacion estado) {
        this.estado = estado;
    }
}