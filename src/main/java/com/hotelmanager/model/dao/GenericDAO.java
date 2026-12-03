package com.hotelmanager.model.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GenericDAO<T> {
    void guardar(T entidad) throws SQLException;
    Optional<T> buscarPorId(Long id) throws SQLException;
    List<T> listarTodos() throws SQLException;
    boolean actualizar(T entidad) throws SQLException;
    boolean eliminar(Long id) throws SQLException;
}