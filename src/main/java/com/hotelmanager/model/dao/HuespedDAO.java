package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Huesped;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class HuespedDAO extends AbstractDAO<Huesped> {

    private static final String TABLE_NAME = "HUESPED";

    private static final String INSERT_SQL = """
            INSERT INTO HUESPED (nombre, apellido, documento, telefono, email)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE HUESPED
            SET nombre = ?, apellido = ?, documento = ?, telefono = ?, email = ?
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
    protected Huesped mapResultSet(ResultSet resultSet) throws SQLException {
        Huesped huesped = new Huesped();

        huesped.setId(resultSet.getLong("id"));
        huesped.setNombre(resultSet.getString("nombre"));
        huesped.setApellido(resultSet.getString("apellido"));
        huesped.setDocumento(resultSet.getString("documento"));
        huesped.setTelefono(resultSet.getString("telefono"));
        huesped.setEmail(resultSet.getString("email"));

        return huesped;
    }

    @Override
    protected void setInsertParameters(
            PreparedStatement statement, Huesped huesped) throws SQLException {

        statement.setString(1, huesped.getNombre());
        statement.setString(2, huesped.getApellido());
        statement.setString(3, huesped.getDocumento());
        statement.setString(4, huesped.getTelefono());
        statement.setString(5, huesped.getEmail());
    }

    @Override
    protected void setUpdateParameters(
            PreparedStatement statement, Huesped huesped) throws SQLException {

        statement.setString(1, huesped.getNombre());
        statement.setString(2, huesped.getApellido());
        statement.setString(3, huesped.getDocumento());
        statement.setString(4, huesped.getTelefono());
        statement.setString(5, huesped.getEmail());
        statement.setLong(6, huesped.getId());
    }

    @Override
    protected void setId(Huesped huesped, Long id) {
        huesped.setId(id);
    }

    public Optional<Huesped> buscarPorDocumento(String documento) throws SQLException {

        String sql = "SELECT id, nombre, apellido, documento, telefono, email "
                + "FROM HUESPED WHERE documento = ?";

        try (var connection = com.hotelmanager.config.DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, documento);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSet(resultSet));
                }

                return Optional.empty();
            }
        }
    }
}
