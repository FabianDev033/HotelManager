package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Huesped;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HuespedDAOTest {
    private HuespedDAO dao;
    private String token;
    private Long createdId;

    @BeforeEach
    void setUp() {
        dao = new HuespedDAO();
        token = UUID.randomUUID().toString().replace("-", "");
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
    }

    @Test
    void savesFindsListsUpdatesAndDeletesGuest() throws SQLException {
        Huesped huesped = new Huesped(
                "TestNombre" + token.substring(0, 8),
                "TestApellido",
                "T" + token.substring(0, 24),
                "+54 11 5555 0101",
                "huesped-" + token + "@example.test");

        dao.guardar(huesped);
        createdId = huesped.getId();
        assertNotNull(createdId);

        Huesped found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(huesped.getDocumento(), found.getDocumento());
        assertEquals(huesped.getNombre(), found.getNombre());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        found.setNombre("Actualizado" + token.substring(0, 8));
        found.setTelefono(null);
        assertTrue(dao.actualizar(found));

        Huesped updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(found.getNombre(), updated.getNombre());
        assertNull(updated.getTelefono());

        assertTrue(dao.eliminar(createdId));
        assertFalse(dao.buscarPorId(createdId).isPresent());
    }

    @Test
    void findsGuestByDocumentAndReturnsEmptyForUnknownDocument() throws SQLException {
        String documento = "D" + token.substring(0, 24);
        Huesped huesped = new Huesped(
                "Busqueda" + token.substring(0, 8),
                "Documento",
                documento,
                null,
                null);

        dao.guardar(huesped);
        createdId = huesped.getId();

        Huesped found = dao.buscarPorDocumento(documento).orElseThrow();
        assertEquals(createdId, found.getId());
        assertEquals(documento, found.getDocumento());
        assertFalse(dao.buscarPorDocumento("X" + token.substring(0, 24)).isPresent());
    }
}
