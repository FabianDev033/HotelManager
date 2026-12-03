package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.PagoDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ReporteService {

    private final PagoDAO pagoDAO;
    private final ReservaDAO reservaDAO;
    private final HabitacionDAO habitacionDAO;

    public ReporteService(
            PagoDAO pagoDAO,
            ReservaDAO reservaDAO,
            HabitacionDAO habitacionDAO) {

        this.pagoDAO = Objects.requireNonNull(pagoDAO);
        this.reservaDAO = Objects.requireNonNull(reservaDAO);
        this.habitacionDAO = Objects.requireNonNull(habitacionDAO);
    }

    public BigDecimal calcularIngresos(
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {

        validarPeriodo(fechaInicio, fechaFin);

        return pagoDAO.listarTodos().stream()
                .filter(pago -> {
                    LocalDate fechaPago = pago.getFecha().toLocalDate();

                    return !fechaPago.isBefore(fechaInicio)
                            && !fechaPago.isAfter(fechaFin);
                })
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<EstadoReserva, Long> contarReservasPorEstado()
            throws SQLException {

        return reservaDAO.listarTodos().stream()
                .collect(Collectors.groupingBy(
                        Reserva::getEstado,
                        Collectors.counting()
                ));
    }

    public Map<EstadoHabitacion, Long> contarHabitacionesPorEstado()
            throws SQLException {

        return habitacionDAO.listarTodos().stream()
                .collect(Collectors.groupingBy(
                        Habitacion::getEstado,
                        Collectors.counting()
                ));
    }

    public long contarReservasEntreFechas(
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {

        validarPeriodo(fechaInicio, fechaFin);

        return reservaDAO.listarTodos().stream()
                .filter(reserva ->
                        !reserva.getFechaEntrada().isBefore(fechaInicio)
                                && !reserva.getFechaEntrada().isAfter(fechaFin)
                )
                .count();
    }

    private void validarPeriodo(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Debe indicar ambas fechas."
            );
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la inicial."
            );
        }
    }
}