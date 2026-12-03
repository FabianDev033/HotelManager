package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class HabitacionService {

    private final HabitacionDAO habitacionDAO;
    private final TipoHabitacionDAO tipoHabitacionDAO;

    public HabitacionService(
            HabitacionDAO habitacionDAO,
            TipoHabitacionDAO tipoHabitacionDAO) {

        this.habitacionDAO = Objects.requireNonNull(habitacionDAO);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
    }

    public Habitacion registrar(Habitacion habitacion) throws SQLException {
        validarDatos(habitacion);

        if (existeNumero(habitacion.getNumero(), null)) {
            throw new IllegalArgumentException(
                    "Ya existe una habitación con ese número."
            );
        }

        validarTipoHabitacion(habitacion.getTipoId());

        habitacionDAO.guardar(habitacion);

        return habitacion;
    }

    public Optional<Habitacion> buscarPorId(Long id) throws SQLException {
        validarId(id);
        return habitacionDAO.buscarPorId(id);
    }

    public List<Habitacion> listarTodos() throws SQLException {
        return habitacionDAO.listarTodos();
    }

    public boolean actualizar(Habitacion habitacion) throws SQLException {
        validarDatos(habitacion);
        validarId(habitacion.getId());

        if (habitacionDAO.buscarPorId(habitacion.getId()).isEmpty()) {
            return false;
        }

        if (existeNumero(habitacion.getNumero(), habitacion.getId())) {
            throw new IllegalArgumentException(
                    "El número ya pertenece a otra habitación."
            );
        }

        validarTipoHabitacion(habitacion.getTipoId());

        return habitacionDAO.actualizar(habitacion);
    }

    private void validarDatos(Habitacion habitacion) {
        if (habitacion == null) {
            throw new IllegalArgumentException(
                    "La habitación no puede ser nula."
            );
        }

        if (habitacion.getNumero() == null || habitacion.getNumero() <= 0) {
            throw new IllegalArgumentException(
                    "El número de habitación debe ser positivo."
            );
        }

        if (habitacion.getPiso() == null || habitacion.getPiso() < 0) {
            throw new IllegalArgumentException(
                    "El piso no puede ser negativo."
            );
        }

        validarId(habitacion.getTipoId());

        if (habitacion.getEstado() == null) {
            throw new IllegalArgumentException(
                    "El estado de la habitación es obligatorio."
            );
        }
    }

    private void validarTipoHabitacion(Long tipoId) throws SQLException {
        if (tipoHabitacionDAO.buscarPorId(tipoId).isEmpty()) {
            throw new IllegalArgumentException(
                    "El tipo de habitación no existe."
            );
        }
    }

    private boolean existeNumero(Integer numero, Long idExcluir)
            throws SQLException {

        return habitacionDAO.listarTodos().stream()
                .anyMatch(habitacion ->
                        habitacion.getNumero().equals(numero)
                                && !Objects.equals(
                                        habitacion.getId(),
                                        idExcluir
                                )
                );
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número positivo."
            );
        }
    }
}