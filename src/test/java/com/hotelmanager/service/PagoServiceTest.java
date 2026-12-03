
package com.hotelmanager.service;

import com.hotelmanager.model.dao.PagoDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.model.enums.MetodoPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoDAO pagoDAO;

    @Mock
    private ReservaDAO reservaDAO;

    private PagoService pagoService;

    @BeforeEach
    void setUp() {
        pagoService = new PagoService(pagoDAO, reservaDAO);
    }

    @Test
    void registrarGuardaPagoValido() throws SQLException {
        Pago pago = crearPago(1L, "500.00");

        Reserva reserva = crearReserva(
                1L, "1000.00", EstadoReserva.CONFIRMADA
        );

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(pagoDAO.listarTodos()).thenReturn(List.of());

        Pago resultado = pagoService.registrar(pago);

        assertSame(pago, resultado);
        assertNotNull(resultado.getFecha());
        verify(pagoDAO).guardar(pago);
    }

    @Test
    void registrarConservaFechaExistente() throws SQLException {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 3, 15, 30);
        Pago pago = crearPago(1L, "500.00");
        pago.setFecha(fecha);

        Reserva reserva = crearReserva(
                1L, "1000.00", EstadoReserva.CONFIRMADA
        );

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(pagoDAO.listarTodos()).thenReturn(List.of());

        pagoService.registrar(pago);

        assertEquals(fecha, pago.getFecha());
    }

    @Test
    void registrarRechazaPagoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(null)
        );

        verifyNoInteractions(pagoDAO, reservaDAO);
    }

    @Test
    void registrarRechazaReservaNula() {
        Pago pago = crearPago(null, "500.00");

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );
    }

    @Test
    void registrarRechazaMontoNulo() {
        Pago pago = crearPago(1L, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );
    }

    @Test
    void registrarRechazaMontoCeroONegativo() {
        Pago pagoCero = crearPago(1L, "0");
        Pago pagoNegativo = crearPago(1L, "-100");

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pagoCero)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pagoNegativo)
        );
    }

    @Test
    void registrarRechazaMetodoPagoNulo() {
        Pago pago = crearPago(1L, "500.00");
        pago.setMetodoPago(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );
    }

    @Test
    void registrarRechazaReservaInexistente() throws SQLException {
        Pago pago = crearPago(1L, "500.00");

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );

        verify(pagoDAO, never()).guardar(any());
    }

    @Test
    void registrarRechazaReservaCancelada() throws SQLException {
        Pago pago = crearPago(1L, "500.00");

        Reserva reserva = crearReserva(
                1L, "1000.00", EstadoReserva.CANCELADA
        );

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );

        verify(pagoDAO, never()).guardar(any());
    }

    @Test
    void registrarRechazaPagoSuperiorAlSaldo() throws SQLException {
        Pago pago = crearPago(1L, "600.00");

        Reserva reserva = crearReserva(
                1L, "1000.00", EstadoReserva.CONFIRMADA
        );

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(pagoDAO.listarTodos()).thenReturn(
                List.of(crearPago(1L, "500.00"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.registrar(pago)
        );

        verify(pagoDAO, never()).guardar(any());
    }

    @Test
    void listarPorReservaDevuelveSoloSusPagos() throws SQLException {
        Pago pago1 = crearPago(1L, "300.00");
        Pago pago2 = crearPago(2L, "200.00");
        Pago pago3 = crearPago(1L, "100.00");

        when(pagoDAO.listarTodos())
                .thenReturn(List.of(pago1, pago2, pago3));

        List<Pago> resultado = pagoService.listarPorReserva(1L);

        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(pago1));
        assertTrue(resultado.contains(pago3));
        assertFalse(resultado.contains(pago2));
    }

    @Test
    void listarPorReservaRechazaIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.listarPorReserva(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.listarPorReserva(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.listarPorReserva(-1L)
        );

        verifyNoInteractions(pagoDAO);
    }

    @Test
    void calcularTotalPagadoSumaLosPagos() throws SQLException {
        when(pagoDAO.listarTodos()).thenReturn(List.of(
                crearPago(1L, "300.50"),
                crearPago(1L, "200.25"),
                crearPago(2L, "900.00")
        ));

        BigDecimal resultado =
                pagoService.calcularTotalPagado(1L);

        assertEquals(
                0,
                new BigDecimal("500.75").compareTo(resultado)
        );
    }

    @Test
    void calcularTotalPagadoSinPagosDevuelveCero()
            throws SQLException {

        when(pagoDAO.listarTodos()).thenReturn(List.of());

        BigDecimal resultado =
                pagoService.calcularTotalPagado(1L);

        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void calcularSaldoPendienteRestaPagosAlTotal()
            throws SQLException {

        Reserva reserva = crearReserva(
                1L, "1000.00", EstadoReserva.CONFIRMADA
        );

        when(pagoDAO.listarTodos()).thenReturn(List.of(
                crearPago(1L, "300.00"),
                crearPago(1L, "200.00")
        ));

        BigDecimal resultado =
                pagoService.calcularSaldoPendiente(reserva);

        assertEquals(
                0,
                new BigDecimal("500.00").compareTo(resultado)
        );
    }

    @Test
    void calcularSaldoPendienteRechazaReservaNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.calcularSaldoPendiente(null)
        );
    }

    @Test
    void calcularSaldoPendienteRechazaReservaSinId() {
        Reserva reserva = crearReserva(
                null, "1000.00", EstadoReserva.CONFIRMADA
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pagoService.calcularSaldoPendiente(reserva)
        );
    }

    private Pago crearPago(Long reservaId, String monto) {
        return new Pago(
                reservaId,
                null,
                monto == null ? null : new BigDecimal(monto),
                MetodoPago.EFECTIVO
        );
    }

    private Reserva crearReserva(
            Long id,
            String total,
            EstadoReserva estado) {

        Reserva reserva = new Reserva();
        reserva.setId(id);
        reserva.setTotal(new BigDecimal(total));
        reserva.setEstado(estado);

        return reserva;
    }
}
