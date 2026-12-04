package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.TipoHabitacion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TipoHabitacionDAOTest {
    private TipoHabitacionDAO dao;
    private String nombre;
    private Long createdId;

    @BeforeEach
    void setUp() {
        dao = new TipoHabitacionDAO();
        nombre = "Test-" + UUID.randomUUID().toString().replace("-", "");
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
    }

    @Test
    void savesFindsListsUpdatesAndDeletesRoomType() throws SQLException {
        TipoHabitacion tipo = new TipoHabitacion(
                nombre, 2, new BigDecimal("125.50"), "Tipo de prueba");

        dao.guardar(tipo);
        createdId = tipo.getId();
        assertNotNull(createdId);

        TipoHabitacion found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(nombre, found.getNombre());
        assertEquals(2, found.getCapacidad());
        assertMoneyEquals("125.50", found.getPrecioPorNoche());
        assertEquals("Tipo de prueba", found.getDescripcion());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        found.setNombre(nombre + "-actualizado");
        found.setCapacidad(3);
        found.setPrecioPorNoche(new BigDecimal("175.25"));
        found.setDescripcion("Descripción actualizada");
        assertTrue(dao.actualizar(found));

        TipoHabitacion updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(found.getNombre(), updated.getNombre());
        assertEquals(3, updated.getCapacidad());
        assertMoneyEquals("175.25", updated.getPrecioPorNoche());
        assertEquals("Descripción actualizada", updated.getDescripcion());

        assertTrue(dao.eliminar(createdId));
        assertTrue(dao.buscarPorId(createdId).isEmpty());
    }

    private void assertMoneyEquals(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
