package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HabitacionDAOTest {
    private HabitacionDAO dao;
    private TipoHabitacionDAO tipoDAO;
    private Long tipoId;
    private Long createdId;
    private Integer numero;

    @BeforeEach
    void setUp() throws SQLException {
        dao = new HabitacionDAO();
        tipoDAO = new TipoHabitacionDAO();

        String uniqueName = "Test-" + UUID.randomUUID().toString().replace("-", "");
        TipoHabitacion tipo = new TipoHabitacion(
                uniqueName, 3, new BigDecimal("99.00"), "Tipo auxiliar de prueba");
        tipoDAO.guardar(tipo);
        tipoId = tipo.getId();
        numero = numeroDisponible();
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
        if (tipoId != null) {
            tipoDAO.eliminar(tipoId);
        }
    }

    @Test
    void savesFindsListsUpdatesAndDeletesRoom() throws SQLException {
        Habitacion habitacion = new Habitacion(
                numero, 2, tipoId, EstadoHabitacion.DISPONIBLE);

        dao.guardar(habitacion);
        createdId = habitacion.getId();
        assertNotNull(createdId);

        Habitacion found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(numero, found.getNumero());
        assertEquals(2, found.getPiso());
        assertEquals(tipoId, found.getTipoId());
        assertEquals(EstadoHabitacion.DISPONIBLE, found.getEstado());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        found.setPiso(3);
        found.setEstado(EstadoHabitacion.MANTENIMIENTO);
        assertTrue(dao.actualizar(found));

        Habitacion updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(3, updated.getPiso());
        assertEquals(EstadoHabitacion.MANTENIMIENTO, updated.getEstado());

        assertTrue(dao.eliminar(createdId));
        assertTrue(dao.buscarPorId(createdId).isEmpty());
    }

    private Integer numeroDisponible() throws SQLException {
        Set<Integer> usedNumbers = dao.listarTodos().stream()
                .map(Habitacion::getNumero)
                .collect(Collectors.toSet());

        for (int attempt = 0; attempt < 100; attempt++) {
            int candidate = ThreadLocalRandom.current()
                    .nextInt(1_000_000_000, 2_000_000_000);
            if (!usedNumbers.contains(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No se encontró un número libre para la prueba.");
    }
}
