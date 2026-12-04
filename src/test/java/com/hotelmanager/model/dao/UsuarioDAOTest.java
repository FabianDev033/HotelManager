package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.model.enums.RolUsuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioDAOTest {
    private UsuarioDAO dao;
    private String token;
    private Long createdId;

    @BeforeEach
    void setUp() {
        dao = new UsuarioDAO();
        token = UUID.randomUUID().toString().replace("-", "");
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
    }

    @Test
    void savesFindsListsUpdatesAndDeletesUser() throws SQLException {
        String username = "test_" + token;
        Usuario usuario = new Usuario(
                username, "test-hash-" + token, RolUsuario.ADMIN);

        dao.guardar(usuario);
        createdId = usuario.getId();
        assertNotNull(createdId);

        Usuario found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(username, found.getUsername());
        assertEquals(usuario.getPasswordHash(), found.getPasswordHash());
        assertEquals(RolUsuario.ADMIN, found.getRol());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        found.setUsername(username + "_updated");
        found.setPasswordHash("updated-test-hash-" + token);
        found.setRol(RolUsuario.RECEPCIONISTA);
        assertTrue(dao.actualizar(found));

        Usuario updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(found.getUsername(), updated.getUsername());
        assertEquals(found.getPasswordHash(), updated.getPasswordHash());
        assertEquals(RolUsuario.RECEPCIONISTA, updated.getRol());

        assertTrue(dao.eliminar(createdId));
        assertTrue(dao.buscarPorId(createdId).isEmpty());
    }

    @Test
    void findsUserByUsernameAndReturnsEmptyForUnknownUsername() throws SQLException {
        String username = "lookup_" + token;
        Usuario usuario = new Usuario(
                username, "test-hash-" + token, RolUsuario.RECEPCIONISTA);

        dao.guardar(usuario);
        createdId = usuario.getId();

        Usuario found = dao.buscarPorUsername(username).orElseThrow();
        assertEquals(createdId, found.getId());
        assertEquals(username, found.getUsername());
        assertFalse(dao.buscarPorUsername("missing_" + token).isPresent());
    }
}
