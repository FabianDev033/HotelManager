package com.hotelmanager.controller;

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
class CheckOutControllerTest {
    @Mock ReservaService reservas; @Mock HuespedService huespedes; @Mock HabitacionService habitaciones; @Mock PagoService pagos; @Mock EstadiaService estadia;
    @InjectMocks CheckOutController controller;

    @Test void cargarSoloEstadiasActivasConCuenta() throws Exception {
        Huesped guest = new Huesped("Ana", "Pérez", "1", null, null); guest.setId(1L);
        Habitacion room = new Habitacion(101, 1, 1L, null); room.setId(2L);
        Reserva current = new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),2,EstadoReserva.EN_CURSO,new BigDecimal("200")); current.setId(7L);
        Reserva finished = new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),2,EstadoReserva.FINALIZADA,BigDecimal.ZERO);
        when(huespedes.listarTodos()).thenReturn(List.of(guest)); when(habitaciones.listarTodos()).thenReturn(List.of(room)); when(reservas.listarTodos()).thenReturn(List.of(current,finished));
        when(pagos.calcularTotalPagado(7L)).thenReturn(new BigDecimal("50")); when(pagos.calcularSaldoPendiente(current)).thenReturn(new BigDecimal("150"));
        AsyncResult<List<CheckOutController.StayRow>> result = new AsyncResult<>(); controller.cargar(x->{},result.success(),result.failure());
        var row=result.awaitValue().get(0); assertEquals("Ana Pérez",row.huesped()); assertEquals("101",row.habitacion());
        assertEquals(new BigDecimal("200"),row.total()); assertEquals(new BigDecimal("50"),row.pagado()); assertEquals(new BigDecimal("150"),row.saldo());
    }

    @Test void registraSalidaYExponeErrorDeValidacion() throws Exception {
        AsyncResult<Boolean> ok=new AsyncResult<>(); controller.registrarSalida(7L,x->{},ok.success(),ok.failure()); assertTrue(ok.awaitValue()); verify(estadia).registrarSalida(7L);
        doThrow(new IllegalArgumentException("saldo pendiente")).when(estadia).registrarSalida(8L);
        AsyncResult<Boolean> bad=new AsyncResult<>(); controller.registrarSalida(8L,x->{},bad.success(),bad.failure()); assertEquals("saldo pendiente",bad.awaitError());
    }

    @Test void alCargarDesenvuelveErroresDeLaCuenta() throws Exception {
        Reserva current=new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),1,EstadoReserva.EN_CURSO,BigDecimal.TEN); current.setId(7L);
        when(huespedes.listarTodos()).thenReturn(List.of()); when(habitaciones.listarTodos()).thenReturn(List.of()); when(reservas.listarTodos()).thenReturn(List.of(current));
        when(pagos.calcularTotalPagado(7L)).thenReturn(BigDecimal.ZERO);
        when(pagos.calcularSaldoPendiente(current)).thenThrow(new IllegalArgumentException("cuenta inválida"));
        AsyncResult<List<CheckOutController.StayRow>> result=new AsyncResult<>(); controller.cargar(x->{},result.success(),result.failure());
        assertEquals("cuenta inválida",result.awaitError());
    }
}
