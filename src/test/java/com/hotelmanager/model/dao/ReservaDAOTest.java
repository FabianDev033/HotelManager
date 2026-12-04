package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaDAOTest {
    private ReservaDAO dao;
    private HuespedDAO huespedDAO;
    private HabitacionDAO habitacionDAO;
    private TipoHabitacionDAO tipoDAO;
    private Long huespedId;
    private Long habitacionId;
    private Long tipoId;
    private Long createdId;
    private String token;

    @BeforeEach
    void setUp() throws SQLException {
        dao = new ReservaDAO();
        huespedDAO = new HuespedDAO();
        habitacionDAO = new HabitacionDAO();
        tipoDAO = new TipoHabitacionDAO();
        token = UUID.randomUUID().toString().replace("-", "");

        Huesped huesped = new Huesped(
                "Reserva" + token.substring(0, 8), "Test",
                "R" + token.substring(0, 24), null, null);
        huespedDAO.guardar(huesped);
        huespedId = huesped.getId();

        TipoHabitacion tipo = new TipoHabitacion(
                "Reserva-" + token, 2, new BigDecimal("150.00"), "Tipo auxiliar");
        tipoDAO.guardar(tipo);
        tipoId = tipo.getId();

        Habitacion habitacion = new Habitacion(
                numeroDisponible(), 1, tipoId, EstadoHabitacion.DISPONIBLE);
        habitacionDAO.guardar(habitacion);
        habitacionId = habitacion.getId();
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
        if (habitacionId != null) {
            habitacionDAO.eliminar(habitacionId);
        }
        if (tipoId != null) {
            tipoDAO.eliminar(tipoId);
        }
        if (huespedId != null) {
            huespedDAO.eliminar(huespedId);
        }
    }

    @Test
    void savesFindsListsUpdatesAndDeletesReservation() throws SQLException {
        LocalDate entrada = LocalDate.of(2040, 1, 10);
        LocalDate salida = LocalDate.of(2040, 1, 13);
        Reserva reserva = new Reserva(
                huespedId, habitacionId, entrada, salida,
                2, EstadoReserva.CONFIRMADA, new BigDecimal("450.00"));

        dao.guardar(reserva);
        createdId = reserva.getId();
        assertNotNull(createdId);

        Reserva found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(huespedId, found.getHuespedId());
        assertEquals(habitacionId, found.getHabitacionId());
        assertEquals(entrada, found.getFechaEntrada());
        assertEquals(salida, found.getFechaSalida());
        assertEquals(2, found.getCantidadPersonas());
        assertEquals(EstadoReserva.CONFIRMADA, found.getEstado());
        assertMoneyEquals("450.00", found.getTotal());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        found.setFechaEntrada(LocalDate.of(2041, 2, 10));
        found.setFechaSalida(LocalDate.of(2041, 2, 14));
        found.setCantidadPersonas(1);
        found.setEstado(EstadoReserva.EN_CURSO);
        found.setTotal(new BigDecimal("600.25"));
        assertTrue(dao.actualizar(found));

        Reserva updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(LocalDate.of(2041, 2, 10), updated.getFechaEntrada());
        assertEquals(LocalDate.of(2041, 2, 14), updated.getFechaSalida());
        assertEquals(1, updated.getCantidadPersonas());
        assertEquals(EstadoReserva.EN_CURSO, updated.getEstado());
        assertMoneyEquals("600.25", updated.getTotal());

        assertTrue(dao.eliminar(createdId));
        assertTrue(dao.buscarPorId(createdId).isEmpty());
    }

    private Integer numeroDisponible() throws SQLException {
        Set<Integer> usedNumbers = habitacionDAO.listarTodos().stream()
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

    private void assertMoneyEquals(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
