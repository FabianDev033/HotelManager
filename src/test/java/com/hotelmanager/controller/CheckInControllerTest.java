package com.hotelmanager.controller;

import com.hotelmanager.model.entity.*;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckInControllerTest {
    @Mock ReservaService reservas; @Mock HuespedService huespedes; @Mock HabitacionService habitaciones; @Mock EstadiaService estadia;
    @InjectMocks CheckInController controller;

    @Test void cargarFiltraConfirmadasYCompletaDatos() throws Exception {
        Huesped guest = new Huesped("Ana", "Pérez", "1", null, null); guest.setId(1L);
        Habitacion room = new Habitacion(101, 1, 1L, null); room.setId(2L);
        Reserva confirmed = new Reserva(1L,2L,LocalDate.of(2026,12,4),LocalDate.of(2026,12,6),2,EstadoReserva.CONFIRMADA,null); confirmed.setId(7L);
        Reserva pending = new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),2,EstadoReserva.PENDIENTE,null);
        when(huespedes.listarTodos()).thenReturn(List.of(guest)); when(habitaciones.listarTodos()).thenReturn(List.of(room)); when(reservas.listarTodos()).thenReturn(List.of(confirmed,pending));
        AsyncResult<List<CheckInController.StayRow>> result = new AsyncResult<>(); controller.cargar(x->{},result.success(),result.failure());
        var rows=result.awaitValue(); assertEquals(1,rows.size()); assertEquals("Ana Pérez",rows.get(0).huesped()); assertEquals("101",rows.get(0).habitacion());
        assertTrue(rows.get(0).toString().contains("04/12/2026"));
    }

    @Test void faltaHuespedYHabitacionUsaFallbackYRegistraIngreso() throws Exception {
        Reserva r = new Reserva(8L,9L,LocalDate.now(),LocalDate.now().plusDays(1),1,EstadoReserva.CONFIRMADA,null); r.setId(3L);
        when(huespedes.listarTodos()).thenReturn(List.of()); when(habitaciones.listarTodos()).thenReturn(List.of()); when(reservas.listarTodos()).thenReturn(List.of(r));
        AsyncResult<List<CheckInController.StayRow>> loaded = new AsyncResult<>(); controller.cargar(x->{},loaded.success(),loaded.failure());
        var row=loaded.awaitValue().get(0); assertEquals("Huésped 8",row.huesped()); assertEquals("—",row.habitacion());
        AsyncResult<Boolean> registered = new AsyncResult<>(); controller.registrarIngreso(3L,x->{},registered.success(),registered.failure());
        assertTrue(registered.awaitValue()); verify(estadia).registrarIngreso(3L);
        doThrow(new SQLException("offline")).when(estadia).registrarIngreso(4L);
        AsyncResult<Boolean> failed = new AsyncResult<>(); controller.registrarIngreso(4L,x->{},failed.success(),failed.failure());
        assertTrue(failed.awaitError().contains("Revisá la conexión"));
    }
}
