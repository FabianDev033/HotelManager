package com.hotelmanager.service;

import com.hotelmanager.model.dao.HuespedDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ReservaService {

    private final ReservaDAO reservaDAO;
    private final HuespedDAO huespedDAO;
    private final TipoHabitacionDAO tipoHabitacionDAO;
    private final DisponibilidadService disponibilidadService;

    public ReservaService(
            ReservaDAO reservaDAO,
            HuespedDAO huespedDAO,
            TipoHabitacionDAO tipoHabitacionDAO,
            DisponibilidadService disponibilidadService) {

        this.reservaDAO = Objects.requireNonNull(reservaDAO);
        this.huespedDAO = Objects.requireNonNull(huespedDAO);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
        this.disponibilidadService = Objects.requireNonNull(disponibilidadService);
    }

    public Reserva registrar(
            Long huespedId,
            Long habitacionId,
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            Integer cantidadPersonas) throws SQLException {

        validarId(huespedId, "El huésped");
        validarId(habitacionId, "La habitación");

        if (huespedDAO.buscarPorId(huespedId).isEmpty()) {
            throw new IllegalArgumentException(
                    "El huésped no existe."
            );
        }

        List<Habitacion> disponibles =
                disponibilidadService.buscarDisponibles(
                        fechaEntrada,
                        fechaSalida,
                        cantidadPersonas
                );

        Habitacion habitacion = disponibles.stream()
                .filter(h -> h.getId().equals(habitacionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "La habitación no está disponible para esas fechas."
                ));

        TipoHabitacion tipo = tipoHabitacionDAO
                .buscarPorId(habitacion.getTipoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El tipo de habitación no existe."
                ));

        long noches = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);

        BigDecimal total = tipo.getPrecioPorNoche()
                .multiply(BigDecimal.valueOf(noches));

        Reserva reserva = new Reserva(
                huespedId,
                habitacionId,
                fechaEntrada,
                fechaSalida,
                cantidadPersonas,
                EstadoReserva.PENDIENTE,
                total
        );

        reservaDAO.guardar(reserva);

        return reserva;
    }

    public Optional<Reserva> buscarPorId(Long id) throws SQLException {
        validarId(id, "El ID de reserva");
        return reservaDAO.buscarPorId(id);
    }

    public List<Reserva> listarTodos() throws SQLException {
        return reservaDAO.listarTodos();
    }

    public boolean confirmar(Long id) throws SQLException {
        Reserva reserva = obtenerReserva(id);

        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new IllegalArgumentException(
                    "Solo se pueden confirmar reservas pendientes."
            );
        }

        reserva.setEstado(EstadoReserva.CONFIRMADA);

        return reservaDAO.actualizar(reserva);
    }

    public boolean cancelar(Long id) throws SQLException {
        Reserva reserva = obtenerReserva(id);

        if (reserva.getEstado() != EstadoReserva.PENDIENTE
                && reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new IllegalArgumentException(
                    "Solo se pueden cancelar reservas pendientes o confirmadas."
            );
        }

        reserva.setEstado(EstadoReserva.CANCELADA);

        return reservaDAO.actualizar(reserva);
    }

    private Reserva obtenerReserva(Long id) throws SQLException {
        validarId(id, "El ID de reserva");

        return reservaDAO.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La reserva no existe."
                ));
    }

    private void validarId(Long id, String campo) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    campo + " debe ser un ID positivo."
            );
        }
    }
}