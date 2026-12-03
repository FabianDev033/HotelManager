package com.hotelmanager.model.dao;

import com.hotelmanager.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDAO<T> implements GenericDAO<T> {

    // Información que cada DAO concreto debe proporcionar.
    protected abstract String getTableName();
    protected abstract String getInsertSql();
    protected abstract String getUpdateSql();

    // Conversión de una fila SQL a una entidad Java.
    protected abstract T mapResultSet(ResultSet resultSet) throws SQLException;


    // Asignación de parámetros para INSERT y UPDATE.
    protected abstract void setInsertParameters(
            PreparedStatement statement, T entidad) throws SQLException;

    protected abstract void setUpdateParameters(
            PreparedStatement statement, T entidad) throws SQLException;

    // Asignación del ID generado a la entidad.
    protected abstract void setId(T entidad, Long id);


    @Override
    public void guardar(T entidad) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     getInsertSql(), Statement.RETURN_GENERATED_KEYS)) {

            setInsertParameters(statement, entidad);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    setId(entidad, generatedKeys.getLong(1));
                } else {
                    throw new SQLException("No se pudo obtener el ID generado.");
                }
            }
        }
    }


    @Override
    public Optional<T> buscarPorId(Long id) throws SQLException {

        String sql = "SELECT * FROM " + getTableName() + " WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapResultSet(resultSet));
                }

                return Optional.empty();
            }
        }
    }


    @Override
    public List<T> listarTodos() throws SQLException {

        String sql = "SELECT * FROM " + getTableName();

        List<T> entidades = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                entidades.add(mapResultSet(resultSet));
            }
        }

        return entidades;
    }


    @Override
    public boolean actualizar(T entidad) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(getUpdateSql())) {

            setUpdateParameters(statement, entidad);

            return statement.executeUpdate() > 0;
        }
    }


    @Override
    public boolean eliminar(Long id) throws SQLException {

        String sql = "DELETE FROM " + getTableName() + " WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;
        }
    }
}