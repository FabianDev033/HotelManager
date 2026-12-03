package com.hotelmanager.model.dao;

import com.hotelmanager.config.DatabaseConnection;
import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.model.enums.RolUsuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO extends AbstractDAO<Usuario> {

    private static final String TABLE_NAME = "USUARIO";

    private static final String INSERT_SQL = """
            INSERT INTO USUARIO (username, password_hash, rol)
            VALUES (?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE USUARIO
            SET username = ?, password_hash = ?, rol = ?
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
    protected Usuario mapResultSet(ResultSet resultSet) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getLong("id"));
        usuario.setUsername(resultSet.getString("username"));
        usuario.setPasswordHash(resultSet.getString("password_hash"));
        usuario.setRol(RolUsuario.valueOf(resultSet.getString("rol")));
        return usuario;
    }

    @Override
    protected void setInsertParameters(PreparedStatement statement, Usuario usuario)
            throws SQLException {
        statement.setString(1, usuario.getUsername());
        statement.setString(2, usuario.getPasswordHash());
        statement.setString(3, usuario.getRol().name());
    }

    @Override
    protected void setUpdateParameters(PreparedStatement statement, Usuario usuario)
            throws SQLException {
        statement.setString(1, usuario.getUsername());
        statement.setString(2, usuario.getPasswordHash());
        statement.setString(3, usuario.getRol().name());
        statement.setLong(4, usuario.getId());
    }

    @Override
    protected void setId(Usuario usuario, Long id) {
        usuario.setId(id);
    }

    public Optional<Usuario> buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, rol FROM USUARIO WHERE username = ?";

        try (var connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSet(resultSet));
                }
                return Optional.empty();
            }
        }
    }
}
