package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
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
import java.time.ZoneId;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {
    @Mock HuespedService huespedes; @Mock HabitacionService habitaciones; @Mock ReservaService reservas; @Mock ReporteService reportes; @Mock TipoHabitacionDAO tipos;
    @InjectMocks DashboardController controller;

    @Test void calculaIndicadoresLlegadasYOcupacionPorTipo() throws Exception {
        LocalDate today=LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        Huesped guest=new Huesped("Ana","Pérez","1",null,null); guest.setId(1L);
        Habitacion occupied=new Habitacion(101,1,3L,EstadoHabitacion.OCUPADA); occupied.setId(10L);
        Habitacion free=new Habitacion(102,1,3L,EstadoHabitacion.DISPONIBLE); free.setId(11L);
        Habitacion maintenance=new Habitacion(103,1,3L,EstadoHabitacion.MANTENIMIENTO); maintenance.setId(12L);
        Reserva arrival=new Reserva(1L,10L,today,today.plusDays(2),1,EstadoReserva.CONFIRMADA,BigDecimal.TEN);
        Reserva active=new Reserva(1L,11L,today.plusDays(3),today.plusDays(4),1,EstadoReserva.PENDIENTE,BigDecimal.TEN);
        Reserva cancelled=new Reserva(1L,11L,today,today.plusDays(1),1,EstadoReserva.CANCELADA,BigDecimal.TEN);
        TipoHabitacion type=new TipoHabitacion("Suite",2,BigDecimal.TEN,null); type.setId(3L);
        when(huespedes.listarTodos()).thenReturn(List.of(guest)); when(habitaciones.listarTodos()).thenReturn(List.of(occupied,free,maintenance));
        when(reservas.listarTodos()).thenReturn(List.of(arrival,active,cancelled)); when(tipos.listarTodos()).thenReturn(List.of(type)); when(reportes.calcularIngresos(any(),any())).thenReturn(new BigDecimal("1200"));
        AsyncResult<DashboardController.DashboardData> result=new AsyncResult<>(); controller.cargar(x->{},result.success(),result.failure()); var data=result.awaitValue();
        assertEquals("50%",data.ocupacion()); assertEquals("1",data.habitacionesDisponibles()); assertEquals("2",data.reservasActivas());
        assertFalse(data.ingresosMes().isBlank()); assertEquals(1,data.llegadas().size()); assertEquals("Ana Pérez",data.llegadas().get(0).huesped());
        assertEquals("101",data.llegadas().get(0).habitacion()); assertEquals("Suite",data.ocupacionPorTipo().get(0).tipo()); assertEquals(50,data.ocupacionPorTipo().get(0).porcentaje());
    }

    @Test void habitacionesNoOperativasDanCeroOcupacionYErrorSeTraduce() throws Exception {
        when(huespedes.listarTodos()).thenReturn(List.of()); when(habitaciones.listarTodos()).thenReturn(List.of()); when(reservas.listarTodos()).thenReturn(List.of());
        when(tipos.listarTodos()).thenReturn(List.of()); when(reportes.calcularIngresos(any(),any())).thenReturn(BigDecimal.ZERO);
        AsyncResult<DashboardController.DashboardData> empty=new AsyncResult<>(); controller.cargar(x->{},empty.success(),empty.failure());
        assertEquals("0%",empty.awaitValue().ocupacion());
        when(huespedes.listarTodos()).thenThrow(new RuntimeException("db")); AsyncResult<DashboardController.DashboardData> failed=new AsyncResult<>();
        controller.cargar(x->{},failed.success(),failed.failure()); assertTrue(failed.awaitError().contains("Revisá la conexión"));
    }
}
