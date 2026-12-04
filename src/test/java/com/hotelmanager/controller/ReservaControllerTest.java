package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.*;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaControllerTest {
    @Mock ReservaService reservaService;
    @Mock DisponibilidadService disponibilidad;
    @Mock HuespedService huespedService;
    @Mock HabitacionService habitacionService;
    @Mock TipoHabitacionDAO tipoDAO;
    @InjectMocks ReservaController controller;

    private Reserva reservation(long guest, long room, LocalDate in, LocalDate out, EstadoReserva state) {
        return new Reserva(guest, room, in, out, 2, state, BigDecimal.valueOf(100));
    }

    @Test void filtrarPorTextoEstadoYFechasIncluyeCrucesDeRango() {
        var r1 = reservation(1, 10, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 4), EstadoReserva.CONFIRMADA);
        var r2 = reservation(2, 20, LocalDate.of(2026, 2, 4), LocalDate.of(2026, 2, 8), EstadoReserva.PENDIENTE);
        List<ReservaController.ReservationRow> rows = List.of(
                new ReservaController.ReservationRow(r1, "Ana Pérez", "ABC", "101"),
                new ReservaController.ReservationRow(r2, "Juan Díaz", "XYZ", "202"));
        assertEquals(List.of(rows.get(0)), controller.filtrar(rows, "  pérez ", null, null, null));
        assertEquals(List.of(rows.get(0)), controller.filtrar(rows, "abc", EstadoReserva.CONFIRMADA, null, null));
        assertEquals(rows, controller.filtrar(rows, "", null, LocalDate.of(2026,2,4), LocalDate.of(2026,2,4)));
        assertThrows(IllegalArgumentException.class, () -> controller.filtrar(rows, null, null,
                LocalDate.of(2026,2,5), LocalDate.of(2026,2,4)));
    }

    @Test void cargarUneHuespedYHabitacionYUsaFallbacks() throws Exception {
        Huesped guest = new Huesped("Ana", "Pérez", "123", null, null); guest.setId(1L);
        Habitacion room = new Habitacion(101, 1, 1L, null); room.setId(10L);
        Reserva known = reservation(1, 10, LocalDate.now(), LocalDate.now().plusDays(1), EstadoReserva.PENDIENTE);
        Reserva missing = reservation(8, 90, LocalDate.now(), LocalDate.now().plusDays(1), EstadoReserva.PENDIENTE);
        when(huespedService.listarTodos()).thenReturn(List.of(guest)); when(habitacionService.listarTodos()).thenReturn(List.of(room));
        when(reservaService.listarTodos()).thenReturn(List.of(known, missing));
        AsyncResult<ReservaController.ReservationSnapshot> result = new AsyncResult<>();
        controller.cargar(x -> {}, result.success(), result.failure()); var snapshot = result.awaitValue();
        assertEquals("Ana Pérez", snapshot.reservas().get(0).huesped()); assertEquals("101", snapshot.reservas().get(0).habitacion());
        assertEquals("Huésped 8", snapshot.reservas().get(1).huesped()); assertEquals("—", snapshot.reservas().get(1).habitacion());
    }

    @Test void buscarDisponiblesEnriqueceYDescribeHabitacion() throws Exception {
        Habitacion room = new Habitacion(101, 1, 3L, null);
        TipoHabitacion type = new TipoHabitacion("Suite", 4, new BigDecimal("99.50"), null); type.setId(3L);
        when(disponibilidad.buscarDisponibles(any(), any(), anyInt())).thenReturn(List.of(room)); when(tipoDAO.listarTodos()).thenReturn(List.of(type));
        AsyncResult<List<ReservaController.RoomOption>> result = new AsyncResult<>();
        controller.buscarDisponibles(LocalDate.now(), LocalDate.now().plusDays(1), 2, x -> {}, result.success(), result.failure());
        var option = result.awaitValue().get(0); assertSame(type, option.tipo()); assertTrue(option.descripcion().contains("capacidad 4"));
        assertTrue(option.descripcion().contains("99.50 / noche"));
    }

    @Test void operacionesDeleganAlServicioYErroresDeValidacionSePropagan() throws Exception {
        Reserva made = reservation(1, 2, LocalDate.now(), LocalDate.now().plusDays(2), EstadoReserva.PENDIENTE);
        when(reservaService.registrar(any(), any(), any(), any(), any())).thenReturn(made);
        AsyncResult<Reserva> create = new AsyncResult<>(); controller.crear(1L,2L,LocalDate.now(),LocalDate.now().plusDays(2),2,x->{},create.success(),create.failure());
        assertSame(made, create.awaitValue());
        when(reservaService.confirmar(4L)).thenThrow(new IllegalArgumentException("estado inválido"));
        AsyncResult<Boolean> confirm = new AsyncResult<>(); controller.confirmar(4L,x->{},confirm.success(),confirm.failure());
        assertEquals("estado inválido", confirm.awaitError());
        when(reservaService.cancelar(5L)).thenReturn(true);
        AsyncResult<Boolean> cancel = new AsyncResult<>(); controller.cancelar(5L,x->{},cancel.success(),cancel.failure()); assertTrue(cancel.awaitValue());
    }
}
