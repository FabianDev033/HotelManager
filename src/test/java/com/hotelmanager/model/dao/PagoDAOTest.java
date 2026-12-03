package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.model.enums.MetodoPago;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagoDAOTest {
    private PagoDAO dao;
    private ReservaDAO reservaDAO;
    private HabitacionDAO habitacionDAO;
    private TipoHabitacionDAO tipoDAO;
    private HuespedDAO huespedDAO;
    private Long reservaId;
    private Long habitacionId;
    private Long tipoId;
    private Long huespedId;
    private Long createdId;
    private String token;

    @BeforeEach
    void setUp() throws SQLException {
        dao = new PagoDAO();
        reservaDAO = new ReservaDAO();
        habitacionDAO = new HabitacionDAO();
        tipoDAO = new TipoHabitacionDAO();
        huespedDAO = new HuespedDAO();
        token = UUID.randomUUID().toString().replace("-", "");

        TipoHabitacion tipo = new TipoHabitacion(
                "Pago-" + token, 2, new BigDecimal("180.00"), "Tipo auxiliar");
        tipoDAO.guardar(tipo);
        tipoId = tipo.getId();

        Huesped huesped = new Huesped(
                "Pago" + token.substring(0, 8), "Test",
                "P" + token.substring(0, 24), null, null);
        huespedDAO.guardar(huesped);
        huespedId = huesped.getId();

        Habitacion habitacion = new Habitacion(
                numeroDisponible(), 1, tipoId, EstadoHabitacion.DISPONIBLE);
        habitacionDAO.guardar(habitacion);
        habitacionId = habitacion.getId();

        Reserva reserva = new Reserva(
                huespedId, habitacionId,
                LocalDate.of(2040, 5, 10), LocalDate.of(2040, 5, 12),
                2, EstadoReserva.CONFIRMADA, new BigDecimal("360.00"));
        reservaDAO.guardar(reserva);
        reservaId = reserva.getId();
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (createdId != null) {
            dao.eliminar(createdId);
        }
        if (reservaId != null) {
            reservaDAO.eliminar(reservaId);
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
    void savesFindsListsUpdatesAndDeletesPayment() throws SQLException {
        LocalDateTime fecha = LocalDateTime.of(2040, 5, 10, 12, 30, 15);
        Pago pago = new Pago(
                reservaId, fecha, new BigDecimal("120.50"), MetodoPago.EFECTIVO);

        dao.guardar(pago);
        createdId = pago.getId();
        assertNotNull(createdId);

        Pago found = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(reservaId, found.getReservaId());
        assertEquals(fecha, found.getFecha());
        assertMoneyEquals("120.50", found.getMonto());
        assertEquals(MetodoPago.EFECTIVO, found.getMetodoPago());
        assertTrue(dao.listarTodos().stream()
                .anyMatch(item -> createdId.equals(item.getId())));

        LocalDateTime fechaActualizada = LocalDateTime.of(2040, 5, 11, 9, 45, 0);
        found.setFecha(fechaActualizada);
        found.setMonto(new BigDecimal("145.75"));
        found.setMetodoPago(MetodoPago.TRANSFERENCIA);
        assertTrue(dao.actualizar(found));

        Pago updated = dao.buscarPorId(createdId).orElseThrow();
        assertEquals(fechaActualizada, updated.getFecha());
        assertMoneyEquals("145.75", updated.getMonto());
        assertEquals(MetodoPago.TRANSFERENCIA, updated.getMetodoPago());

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
