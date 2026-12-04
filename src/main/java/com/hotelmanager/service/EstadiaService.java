package com.hotelmanager.service;

import com.hotelmanager.config.DatabaseConnection;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Applies check-in and check-out transitions atomically across reservation and room. */
public final class EstadiaService {

    public void registrarIngreso(Long reservaId) throws SQLException {
        validarId(reservaId);
        enTransaccion((connection) -> {
            ReservaBloqueada reserva = bloquearReserva(connection, reservaId);
            if (reserva.estado() != EstadoReserva.CONFIRMADA) {
                throw new IllegalArgumentException("Solo se puede registrar el ingreso de una reserva confirmada.");
            }
            EstadoHabitacion estadoHabitacion = bloquearHabitacion(connection, reserva.habitacionId());
            if (estadoHabitacion != EstadoHabitacion.DISPONIBLE) {
                throw new IllegalArgumentException("La habitación no está disponible para registrar el ingreso.");
            }

            actualizarEstado(connection, "RESERVA", "estado", reservaId, EstadoReserva.EN_CURSO.name());
            actualizarEstado(connection, "HABITACION", "estado", reserva.habitacionId(), EstadoHabitacion.OCUPADA.name());
            return null;
        });
    }

    public void registrarSalida(Long reservaId) throws SQLException {
        validarId(reservaId);
        enTransaccion((connection) -> {
            ReservaBloqueada reserva = bloquearReserva(connection, reservaId);
            if (reserva.estado() != EstadoReserva.EN_CURSO) {
                throw new IllegalArgumentException("Solo se puede registrar la salida de una estadía en curso.");
            }
            EstadoHabitacion estadoHabitacion = bloquearHabitacion(connection, reserva.habitacionId());
            if (estadoHabitacion != EstadoHabitacion.OCUPADA) {
                throw new IllegalArgumentException("La habitación no figura como ocupada.");
            }

            actualizarEstado(connection, "RESERVA", "estado", reservaId, EstadoReserva.FINALIZADA.name());
            actualizarEstado(connection, "HABITACION", "estado", reserva.habitacionId(), EstadoHabitacion.LIMPIEZA.name());
            return null;
        });
    }

    private ReservaBloqueada bloquearReserva(Connection connection, Long reservaId) throws SQLException {
        String sql = "SELECT habitacion_id, estado FROM RESERVA WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, reservaId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("La reserva no existe.");
                }
                return new ReservaBloqueada(result.getLong("habitacion_id"),
                        EstadoReserva.valueOf(result.getString("estado")));
            }
        }
    }

    private EstadoHabitacion bloquearHabitacion(Connection connection, Long habitacionId)
            throws SQLException {
        String sql = "SELECT estado FROM HABITACION WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, habitacionId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("La habitación asociada a la reserva no existe.");
                }
                return EstadoHabitacion.valueOf(result.getString("estado"));
            }
        }
    }

    private void actualizarEstado(Connection connection, String tabla, String columna,
                                  Long id, String estado) throws SQLException {
        String sql = "UPDATE " + tabla + " SET " + columna + " = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, estado);
            statement.setLong(2, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el estado de " + tabla + ".");
            }
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID de reserva debe ser positivo.");
        }
    }

    private void enTransaccion(SqlWork<Void> work) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                work.apply(connection);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    private record ReservaBloqueada(Long habitacionId, EstadoReserva estado) {
    }

    @FunctionalInterface
    private interface SqlWork<T> {
        T apply(Connection connection) throws SQLException;
    }
}
