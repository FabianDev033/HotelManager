package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HabitacionDAO extends AbstractDAO<Habitacion> {

    private static final String TABLE_NAME = "HABITACION";

    private static final String INSERT_SQL = """
            INSERT INTO HABITACION (numero, piso, tipo_id, estado)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE HABITACION
            SET numero = ?, piso = ?, tipo_id = ?, estado = ?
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
    protected Habitacion mapResultSet(ResultSet resultSet) throws SQLException {
        Habitacion habitacion = new Habitacion();
        habitacion.setId(resultSet.getLong("id"));
        habitacion.setNumero(resultSet.getInt("numero"));
        habitacion.setPiso(resultSet.getInt("piso"));
        habitacion.setTipoId(resultSet.getLong("tipo_id"));
        habitacion.setEstado(EstadoHabitacion.valueOf(resultSet.getString("estado")));
        return habitacion;
    }

    @Override
    protected void setInsertParameters(
            PreparedStatement statement, Habitacion habitacion) throws SQLException {
        statement.setObject(1, habitacion.getNumero());
        statement.setObject(2, habitacion.getPiso());
        statement.setObject(3, habitacion.getTipoId());
        statement.setString(4, habitacion.getEstado().name());
    }

    @Override
    protected void setUpdateParameters(
            PreparedStatement statement, Habitacion habitacion) throws SQLException {
        statement.setObject(1, habitacion.getNumero());
        statement.setObject(2, habitacion.getPiso());
        statement.setObject(3, habitacion.getTipoId());
        statement.setString(4, habitacion.getEstado().name());
        statement.setLong(5, habitacion.getId());
    }

    @Override
    protected void setId(Habitacion habitacion, Long id) {
        habitacion.setId(id);
    }
}
