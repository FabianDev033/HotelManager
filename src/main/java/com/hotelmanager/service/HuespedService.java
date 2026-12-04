package com.hotelmanager.service;

import com.hotelmanager.model.dao.HuespedDAO;
import com.hotelmanager.model.entity.Huesped;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class HuespedService {

    private final HuespedDAO huespedDAO;

    public HuespedService(HuespedDAO huespedDAO) {
        this.huespedDAO = Objects.requireNonNull(huespedDAO);
    }

    public Huesped registrar(Huesped huesped) throws SQLException {
        validarDatos(huesped);

        Optional<Huesped> existente =
                huespedDAO.buscarPorDocumento(huesped.getDocumento());

        if (existente.isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un huésped con ese documento."
            );
        }

        normalizarDatos(huesped);
        huespedDAO.guardar(huesped);

        return huesped;
    }

    public Optional<Huesped> buscarPorId(Long id) throws SQLException {
        validarId(id);
        return huespedDAO.buscarPorId(id);
    }

    public Optional<Huesped> buscarPorDocumento(String documento)
            throws SQLException {

        validarTextoObligatorio(documento, "El documento");
        return huespedDAO.buscarPorDocumento(documento.trim());
    }

    public List<Huesped> listarTodos() throws SQLException {
        return huespedDAO.listarTodos();
    }

    public boolean actualizar(Huesped huesped) throws SQLException {
        validarDatos(huesped);
        validarId(huesped.getId());

        if (huespedDAO.buscarPorId(huesped.getId()).isEmpty()) {
            return false;
        }

        Optional<Huesped> existente =
                huespedDAO.buscarPorDocumento(huesped.getDocumento().trim());

        if (existente.isPresent()
                && !existente.get().getId().equals(huesped.getId())) {

            throw new IllegalArgumentException(
                    "El documento ya pertenece a otro huésped."
            );
        }

        normalizarDatos(huesped);

        return huespedDAO.actualizar(huesped);
    }

    public boolean eliminar(Long id) throws SQLException {
        validarId(id);
        if (huespedDAO.buscarPorId(id).isEmpty()) {
            return false;
        }

        try {
            return huespedDAO.eliminar(id);
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                throw new IllegalArgumentException(
                        "No se puede eliminar este huésped porque tiene reservas asociadas. "
                                + "El checkout no elimina el historial.", exception);
            }
            throw exception;
        }
    }

    private void validarDatos(Huesped huesped) {
        if (huesped == null) {
            throw new IllegalArgumentException(
                    "El huésped no puede ser nulo."
            );
        }

        validarTextoObligatorio(huesped.getNombre(), "El nombre");
        validarTextoObligatorio(huesped.getApellido(), "El apellido");
        validarTextoObligatorio(huesped.getDocumento(), "El documento");
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número positivo."
            );
        }
    }

    private void validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " es obligatorio."
            );
        }
    }

    private void normalizarDatos(Huesped huesped) {
        huesped.setNombre(huesped.getNombre().trim());
        huesped.setApellido(huesped.getApellido().trim());
        huesped.setDocumento(huesped.getDocumento().trim());
        huesped.setTelefono(normalizarOpcional(huesped.getTelefono()));
        huesped.setEmail(normalizarOpcional(huesped.getEmail()));
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}
