package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DisponibilidadService {

    private final HabitacionDAO habitacionDAO;
    private final ReservaDAO reservaDAO;
    private final TipoHabitacionDAO tipoHabitacionDAO;

    public DisponibilidadService(
            HabitacionDAO habitacionDAO,
            ReservaDAO reservaDAO,
            TipoHabitacionDAO tipoHabitacionDAO) {

        this.habitacionDAO = Objects.requireNonNull(habitacionDAO);
        this.reservaDAO = Objects.requireNonNull(reservaDAO);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
    }

    public List<Habitacion> buscarDisponibles(
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            Integer cantidadPersonas) throws SQLException {

        validarBusqueda(fechaEntrada, fechaSalida, cantidadPersonas);

        List<Habitacion> habitaciones = habitacionDAO.listarTodos();
        List<Reserva> reservas = reservaDAO.listarTodos();

        List<Habitacion> disponibles = new ArrayList<>();

    for (Habitacion habitacion : habitaciones) {

        boolean estadoValido =
                habitacion.getEstado() != null
                        && habitacion.getEstado() != EstadoHabitacion.MANTENIMIENTO
                        && habitacion.getEstado() != EstadoHabitacion.LIMPIEZA;

        Optional<TipoHabitacion> tipo =
                tipoHabitacionDAO.buscarPorId(habitacion.getTipoId());

        boolean capacidadSuficiente =
                tipo.isPresent()
                        && tipo.get().getCapacidad() >= cantidadPersonas;

        boolean tieneConflicto = reservas.stream()
                .anyMatch(reserva ->
                        reserva.getHabitacionId().equals(habitacion.getId())
                                && reserva.getEstado() != EstadoReserva.CANCELADA
                                && seSuperponen(
                                        fechaEntrada,
                                        fechaSalida,
                                        reserva.getFechaEntrada(),
                                        reserva.getFechaSalida()
                                )
                );

        if (estadoValido && capacidadSuficiente && !tieneConflicto) {
            disponibles.add(habitacion);
        }
    }

        return disponibles;
    }

    private boolean seSuperponen(
            LocalDate entradaSolicitada,
            LocalDate salidaSolicitada,
            LocalDate entradaExistente,
            LocalDate salidaExistente) {

        return entradaExistente.isBefore(salidaSolicitada)
                && salidaExistente.isAfter(entradaSolicitada);
    }

    private void validarBusqueda(
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            Integer cantidadPersonas) {

        if (fechaEntrada == null || fechaSalida == null) {
            throw new IllegalArgumentException(
                    "Las fechas de entrada y salida son obligatorias."
            );
        }

        if (!fechaSalida.isAfter(fechaEntrada)) {
            throw new IllegalArgumentException(
                    "La fecha de salida debe ser posterior a la entrada."
            );
        }

        if (cantidadPersonas == null || cantidadPersonas <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de personas debe ser positiva."
            );
        }
    }
}