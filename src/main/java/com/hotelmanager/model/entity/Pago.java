package com.hotelmanager.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.hotelmanager.model.enums.MetodoPago;

public class Pago {

    private Long id;
    private Long reservaId;
    private LocalDateTime fecha;
    private BigDecimal monto;
    private MetodoPago metodoPago;

    public Pago() {
    }

    public Pago(Long reservaId, LocalDateTime fecha,
                BigDecimal monto, MetodoPago metodoPago) {
        this.reservaId = reservaId;
        this.fecha = fecha;
        this.monto = monto;
        this.metodoPago = metodoPago;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReservaId() {
        return reservaId;
    }

    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }
}