package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.TipoHabitacion;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TipoHabitacionDAO extends AbstractDAO<TipoHabitacion> {

    private static final String TABLE_NAME = "TIPO_HABITACION";

    private static final String INSERT_SQL = """
            INSERT INTO TIPO_HABITACION (nombre, capacidad, precio_por_noche, descripcion)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE TIPO_HABITACION
            SET nombre = ?, capacidad = ?, precio_por_noche = ?, descripcion = ?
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
    protected TipoHabitacion mapResultSet(ResultSet resultSet) throws SQLException {
        TipoHabitacion tipoHabitacion = new TipoHabitacion();
        tipoHabitacion.setId(resultSet.getLong("id"));
        tipoHabitacion.setNombre(resultSet.getString("nombre"));
        tipoHabitacion.setCapacidad(resultSet.getInt("capacidad"));
        tipoHabitacion.setPrecioPorNoche(resultSet.getBigDecimal("precio_por_noche"));
        tipoHabitacion.setDescripcion(resultSet.getString("descripcion"));
        return tipoHabitacion;
    }

    @Override
    protected void setInsertParameters(
            PreparedStatement statement, TipoHabitacion tipoHabitacion) throws SQLException {
        statement.setString(1, tipoHabitacion.getNombre());
        statement.setObject(2, tipoHabitacion.getCapacidad());
        statement.setBigDecimal(3, tipoHabitacion.getPrecioPorNoche());
        statement.setString(4, tipoHabitacion.getDescripcion());
    }

    @Override
    protected void setUpdateParameters(
            PreparedStatement statement, TipoHabitacion tipoHabitacion) throws SQLException {
        statement.setString(1, tipoHabitacion.getNombre());
        statement.setObject(2, tipoHabitacion.getCapacidad());
        statement.setBigDecimal(3, tipoHabitacion.getPrecioPorNoche());
        statement.setString(4, tipoHabitacion.getDescripcion());
        statement.setLong(5, tipoHabitacion.getId());
    }

    @Override
    protected void setId(TipoHabitacion tipoHabitacion, Long id) {
        tipoHabitacion.setId(id);
    }
}
