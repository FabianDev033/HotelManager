package com.hotelmanager.controller;

import com.hotelmanager.model.entity.*;
import com.hotelmanager.model.enums.*;
import com.hotelmanager.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoControllerTest {
    @Mock PagoService pagos; @Mock ReservaService reservas; @Mock HuespedService huespedes; @Mock HabitacionService habitaciones;
    @InjectMocks PagoController controller;

    @Test void cargaReservasConReferenciasYFallbacks() throws Exception {
        Huesped guest=new Huesped("Ana","Pérez","1",null,null); guest.setId(1L);
        Habitacion room=new Habitacion(101,1,1L,null); room.setId(2L);
        Reserva known=new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),1,EstadoReserva.CONFIRMADA,BigDecimal.TEN);
        Reserva orphan=new Reserva(8L,9L,LocalDate.now(),LocalDate.now().plusDays(1),1,EstadoReserva.PENDIENTE,BigDecimal.TEN); orphan.setId(9L);
        when(huespedes.listarTodos()).thenReturn(List.of(guest)); when(habitaciones.listarTodos()).thenReturn(List.of(room)); when(reservas.listarTodos()).thenReturn(List.of(known,orphan));
        AsyncResult<List<PagoController.ReservationOption>> result=new AsyncResult<>(); controller.cargarReservas(x->{},result.success(),result.failure()); var options=result.awaitValue();
        assertEquals("Ana Pérez",options.get(0).huesped()); assertTrue(options.get(0).toString().contains("Confirmada"));
        assertEquals("Huésped 8",options.get(1).huesped()); assertEquals("—",options.get(1).habitacion());
    }

    @Test void cuentaSumaPagosCalculaSaldoYOrdenaFechas() throws Exception {
        Reserva reserva=new Reserva(1L,2L,LocalDate.now(),LocalDate.now().plusDays(1),1,EstadoReserva.EN_CURSO,new BigDecimal("100")); reserva.setId(7L);
        Pago older=new Pago(7L,LocalDateTime.of(2026,1,1,10,0),new BigDecimal("20"),MetodoPago.EFECTIVO);
        Pago newer=new Pago(7L,LocalDateTime.of(2026,1,2,10,0),new BigDecimal("30"),MetodoPago.TARJETA);
        when(reservas.buscarPorId(7L)).thenReturn(Optional.of(reserva)); when(pagos.listarPorReserva(7L)).thenReturn(List.of(older,newer)); when(pagos.calcularSaldoPendiente(reserva)).thenReturn(new BigDecimal("50"));
        AsyncResult<PagoController.AccountData> result=new AsyncResult<>(); controller.cargarCuenta(7L,x->{},result.success(),result.failure()); var account=result.awaitValue();
        assertEquals(new BigDecimal("100"),account.total()); assertEquals(new BigDecimal("50"),account.pagado()); assertEquals(new BigDecimal("50"),account.saldo());
        assertEquals(MetodoPago.TARJETA,account.pagos().get(0).metodo()); assertEquals("02/01/2026 10:00",account.pagos().get(0).fecha());
    }

    @Test void cuentaDeReservaInexistenteYRegistroDePago() throws Exception {
        when(reservas.buscarPorId(7L)).thenReturn(Optional.empty()); AsyncResult<PagoController.AccountData> missing=new AsyncResult<>();
        controller.cargarCuenta(7L,x->{},missing.success(),missing.failure()); assertEquals("La reserva ya no existe.",missing.awaitError());
        when(pagos.registrar(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0)); AsyncResult<Pago> payment=new AsyncResult<>();
        controller.registrar(7L,new BigDecimal("15"),MetodoPago.TRANSFERENCIA,x->{},payment.success(),payment.failure());
        Pago saved=payment.awaitValue(); assertEquals(7L,saved.getReservaId()); assertEquals(new BigDecimal("15"),saved.getMonto()); assertEquals(MetodoPago.TRANSFERENCIA,saved.getMetodoPago());
    }
}
