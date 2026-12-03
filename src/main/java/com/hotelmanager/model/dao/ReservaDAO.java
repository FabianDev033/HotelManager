package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReservaDAO extends AbstractDAO<Reserva> {

    private static final String TABLE_NAME = "RESERVA";

    private static final String INSERT_SQL = """
            INSERT INTO RESERVA (
                huesped_id, habitacion_id, fecha_entrada, fecha_salida,
                cantidad_personas, estado, total
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE RESERVA
            SET huesped_id = ?, habitacion_id = ?, fecha_entrada = ?, fecha_salida = ?,
                cantidad_personas = ?, estado = ?, total = ?
            WHERE id = ?
            """;

    @Override
    protected String getTableName() {
        return TABLE_NAME;
    }

    @Override
    protected String getInsertSql() {
        return INSERT_SQL;
    }

    @Override
    protected String getUpdateSql() {
        return UPDATE_SQL;
    }

    @Override
    protected Reserva mapResultSet(ResultSet resultSet) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setId(resultSet.getLong("id"));
        reserva.setHuespedId(resultSet.getLong("huesped_id"));
        reserva.setHabitacionId(resultSet.getLong("habitacion_id"));
        reserva.setFechaEntrada(toLocalDate(resultSet.getDate("fecha_entrada")));
        reserva.setFechaSalida(toLocalDate(resultSet.getDate("fecha_salida")));
        reserva.setCantidadPersonas(resultSet.getInt("cantidad_personas"));
        reserva.setEstado(EstadoReserva.valueOf(resultSet.getString("estado")));
        reserva.setTotal(resultSet.getBigDecimal("total"));
        return reserva;
    }

    @Override
    protected void setInsertParameters(
            PreparedStatement statement, Reserva reserva) throws SQLException {
        statement.setLong(1, reserva.getHuespedId());
        statement.setLong(2, reserva.getHabitacionId());
        statement.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
        statement.setDate(4, Date.valueOf(reserva.getFechaSalida()));
        statement.setInt(5, reserva.getCantidadPersonas());
        statement.setString(6, reserva.getEstado().name());
        statement.setBigDecimal(7, reserva.getTotal());
    }

    @Override
    protected void setUpdateParameters(
            PreparedStatement statement, Reserva reserva) throws SQLException {
        statement.setLong(1, reserva.getHuespedId());
        statement.setLong(2, reserva.getHabitacionId());
        statement.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
        statement.setDate(4, Date.valueOf(reserva.getFechaSalida()));
        statement.setInt(5, reserva.getCantidadPersonas());
        statement.setString(6, reserva.getEstado().name());
        statement.setBigDecimal(7, reserva.getTotal());
        statement.setLong(8, reserva.getId());
    }

    @Override
    protected void setId(Reserva reserva, Long id) {
        reserva.setId(id);
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}
