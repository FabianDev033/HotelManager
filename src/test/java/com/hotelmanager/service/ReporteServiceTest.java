
package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.PagoDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.model.enums.MetodoPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private PagoDAO pagoDAO;

    @Mock
    private ReservaDAO reservaDAO;

    @Mock
    private HabitacionDAO habitacionDAO;

    private ReporteService reporteService;

    @BeforeEach
    void setUp() {
        reporteService = new ReporteService(
                pagoDAO, reservaDAO, habitacionDAO
        );
    }

    @Test
    void calcularIngresosSumaPagosDentroDelPeriodo()
            throws SQLException {

        when(pagoDAO.listarTodos()).thenReturn(List.of(
                crearPago("100.00", LocalDateTime.of(2026, 12, 1, 10, 0)),
                crearPago("200.00", LocalDateTime.of(2026, 12, 3, 15, 0)),
                crearPago("300.00", LocalDateTime.of(2026, 12, 5, 12, 0)),
                crearPago("400.00", LocalDateTime.of(2026, 12, 6, 12, 0))
        ));

        BigDecimal resultado = reporteService.calcularIngresos(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(
                0,
                new BigDecimal("600.00").compareTo(resultado)
        );
    }

    @Test
    void calcularIngresosIncluyeLosExtremosDelPeriodo()
            throws SQLException {

        when(pagoDAO.listarTodos()).thenReturn(List.of(
                crearPago("100.00", LocalDateTime.of(2026, 12, 1, 0, 0)),
                crearPago("200.00", LocalDateTime.of(2026, 12, 5, 23, 59))
        ));

        BigDecimal resultado = reporteService.calcularIngresos(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(
                0,
                new BigDecimal("300.00").compareTo(resultado)
        );
    }

    @Test
    void calcularIngresosSinPagosDevuelveCero()
            throws SQLException {

        when(pagoDAO.listarTodos()).thenReturn(List.of());

        BigDecimal resultado = reporteService.calcularIngresos(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void calcularIngresosRechazaFechasNulas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.calcularIngresos(
                        null, LocalDate.now()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.calcularIngresos(
                        LocalDate.now(), null
                )
        );
    }

    @Test
    void calcularIngresosRechazaPeriodoInvertido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.calcularIngresos(
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 1)
                )
        );
    }

    @Test
    void contarReservasPorEstadoAgrupaCorrectamente()
            throws SQLException {

        when(reservaDAO.listarTodos()).thenReturn(List.of(
                crearReserva(EstadoReserva.CONFIRMADA),
                crearReserva(EstadoReserva.CONFIRMADA),
                crearReserva(EstadoReserva.PENDIENTE),
                crearReserva(EstadoReserva.CANCELADA)
        ));

        Map<EstadoReserva, Long> resultado =
                reporteService.contarReservasPorEstado();

        assertEquals(2L, resultado.get(EstadoReserva.CONFIRMADA));
        assertEquals(1L, resultado.get(EstadoReserva.PENDIENTE));
        assertEquals(1L, resultado.get(EstadoReserva.CANCELADA));
        assertEquals(3, resultado.size());
    }

    @Test
    void contarReservasPorEstadoSinReservasDevuelveMapaVacio()
            throws SQLException {

        when(reservaDAO.listarTodos()).thenReturn(List.of());

        Map<EstadoReserva, Long> resultado =
                reporteService.contarReservasPorEstado();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void contarHabitacionesPorEstadoAgrupaCorrectamente()
            throws SQLException {

        when(habitacionDAO.listarTodos()).thenReturn(List.of(
                crearHabitacion(EstadoHabitacion.DISPONIBLE),
                crearHabitacion(EstadoHabitacion.DISPONIBLE),
                crearHabitacion(EstadoHabitacion.OCUPADA),
                crearHabitacion(EstadoHabitacion.LIMPIEZA),
                crearHabitacion(EstadoHabitacion.MANTENIMIENTO)
        ));

        Map<EstadoHabitacion, Long> resultado =
                reporteService.contarHabitacionesPorEstado();

        assertEquals(2L, resultado.get(EstadoHabitacion.DISPONIBLE));
        assertEquals(1L, resultado.get(EstadoHabitacion.OCUPADA));
        assertEquals(1L, resultado.get(EstadoHabitacion.LIMPIEZA));
        assertEquals(1L, resultado.get(EstadoHabitacion.MANTENIMIENTO));
        assertEquals(4, resultado.size());
    }

    @Test
    void contarHabitacionesPorEstadoSinHabitacionesDevuelveMapaVacio()
            throws SQLException {

        when(habitacionDAO.listarTodos()).thenReturn(List.of());

        Map<EstadoHabitacion, Long> resultado =
                reporteService.contarHabitacionesPorEstado();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void contarReservasEntreFechasCuentaEntradasDelPeriodo()
            throws SQLException {

        when(reservaDAO.listarTodos()).thenReturn(List.of(
                crearReserva(LocalDate.of(2026, 12, 1)),
                crearReserva(LocalDate.of(2026, 12, 3)),
                crearReserva(LocalDate.of(2026, 12, 5)),
                crearReserva(LocalDate.of(2026, 12, 6))
        ));

        long resultado = reporteService.contarReservasEntreFechas(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(3, resultado);
    }

    @Test
    void contarReservasEntreFechasIncluyeLosExtremos()
            throws SQLException {

        when(reservaDAO.listarTodos()).thenReturn(List.of(
                crearReserva(LocalDate.of(2026, 12, 1)),
                crearReserva(LocalDate.of(2026, 12, 5))
        ));

        long resultado = reporteService.contarReservasEntreFechas(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(2, resultado);
    }

    @Test
    void contarReservasEntreFechasSinReservasDevuelveCero()
            throws SQLException {

        when(reservaDAO.listarTodos()).thenReturn(List.of());

        long resultado = reporteService.contarReservasEntreFechas(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(0, resultado);
    }

    @Test
    void contarReservasEntreFechasRechazaFechasNulas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.contarReservasEntreFechas(
                        null, LocalDate.now()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.contarReservasEntreFechas(
                        LocalDate.now(), null
                )
        );
    }

    @Test
    void contarReservasEntreFechasRechazaPeriodoInvertido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.contarReservasEntreFechas(
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 1)
                )
        );
    }

    private Pago crearPago(String monto, LocalDateTime fecha) {
        return new Pago(
                1L, fecha, new BigDecimal(monto), MetodoPago.EFECTIVO
        );
    }

    private Reserva crearReserva(EstadoReserva estado) {
        Reserva reserva = new Reserva();
        reserva.setEstado(estado);
        return reserva;
    }

    private Reserva crearReserva(LocalDate fechaEntrada) {
        Reserva reserva = new Reserva();
        reserva.setFechaEntrada(fechaEntrada);
        return reserva;
    }

    private Habitacion crearHabitacion(EstadoHabitacion estado) {
        Habitacion habitacion = new Habitacion();
        habitacion.setEstado(estado);
        return habitacion;
    }
}
