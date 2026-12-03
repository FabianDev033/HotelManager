package com.hotelmanager.service;

import com.hotelmanager.model.dao.PagoDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

public class PagoService {

    private final PagoDAO pagoDAO;
    private final ReservaDAO reservaDAO;

    public PagoService(PagoDAO pagoDAO, ReservaDAO reservaDAO) {
        this.pagoDAO = Objects.requireNonNull(pagoDAO);
        this.reservaDAO = Objects.requireNonNull(reservaDAO);
    }

    public Pago registrar(Pago pago) throws SQLException {

        if (pago == null) {
            throw new IllegalArgumentException(
                    "El pago no puede ser nulo."
            );
        }

        if (pago.getReservaId() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la reserva."
            );
        }

        if (pago.getMonto() == null
                || pago.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor a cero."
            );
        }

        if (pago.getMetodoPago() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el método de pago."
            );
        }

        Reserva reserva = reservaDAO.buscarPorId(pago.getReservaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La reserva indicada no existe."
                ));

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalArgumentException(
                    "No se pueden registrar pagos de una reserva cancelada."
            );
        }

        BigDecimal saldoPendiente = calcularSaldoPendiente(reserva);

        if (pago.getMonto().compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException(
                    "El pago supera el saldo pendiente."
            );
        }

        if (pago.getFecha() == null) {
            pago.setFecha(LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires")));
        }

        pagoDAO.guardar(pago);

        return pago;
    }

    public List<Pago> listarPorReserva(Long reservaId)
            throws SQLException {

        if (reservaId == null || reservaId <= 0) {
            throw new IllegalArgumentException(
                    "El ID de la reserva no es válido."
            );
        }

        return pagoDAO.listarTodos().stream()
                .filter(pago -> reservaId.equals(pago.getReservaId()))
                .toList();
    }

    public BigDecimal calcularTotalPagado(Long reservaId)
            throws SQLException {

        return listarPorReserva(reservaId).stream()
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularSaldoPendiente(Reserva reserva)
            throws SQLException {

        if (reserva == null || reserva.getId() == null) {
            throw new IllegalArgumentException(
                    "La reserva no es válida."
            );
        }

        BigDecimal totalPagado = calcularTotalPagado(reserva.getId());

        return reserva.getTotal().subtract(totalPagado);
    }
}