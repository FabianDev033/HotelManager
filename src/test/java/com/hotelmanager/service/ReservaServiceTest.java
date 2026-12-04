
package com.hotelmanager.service;

import com.hotelmanager.model.dao.HuespedDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaDAO reservaDAO;

    @Mock
    private HuespedDAO huespedDAO;

    @Mock
    private TipoHabitacionDAO tipoHabitacionDAO;

    @Mock
    private DisponibilidadService disponibilidadService;

    private ReservaService reservaService;

    @BeforeEach
    void setUp() {
        reservaService = new ReservaService(
                reservaDAO,
                huespedDAO,
                tipoHabitacionDAO,
                disponibilidadService
        );
    }

    @Test
    void registrarCreaReservaYCalculaTotal() throws SQLException {
        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 15);

        Habitacion habitacion = crearHabitacion(10L, 1L);
        TipoHabitacion tipo = crearTipoHabitacion("15000.00");

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new Huesped()));

        when(disponibilidadService.buscarDisponibles(
                entrada, salida, 2
        )).thenReturn(List.of(habitacion));

        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(tipo));

        Reserva resultado = reservaService.registrar(
                1L, 10L, entrada, salida, 2
        );

        assertEquals(1L, resultado.getHuespedId());
        assertEquals(10L, resultado.getHabitacionId());
        assertEquals(entrada, resultado.getFechaEntrada());
        assertEquals(salida, resultado.getFechaSalida());
        assertEquals(2, resultado.getCantidadPersonas());
        assertEquals(EstadoReserva.PENDIENTE, resultado.getEstado());

        assertEquals(
                0,
                new BigDecimal("75000.00").compareTo(resultado.getTotal())
        );

        verify(reservaDAO).guardar(resultado);
    }

    @Test
    void registrarRechazaIdDeHuespedInvalido() {
        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 11);

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        null, 10L, entrada, salida, 2
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        0L, 10L, entrada, salida, 2
                )
        );

    verifyNoInteractions(
            huespedDAO,
            disponibilidadService,
            tipoHabitacionDAO,
            reservaDAO
    );
}
    @Test
    void registrarRechazaIdDeHabitacionInvalido() {
        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 11);

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, null, entrada, salida, 2
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, -1L, entrada, salida, 2
                )
        );

        verifyNoInteractions(
                huespedDAO,
                disponibilidadService,
                tipoHabitacionDAO,
                reservaDAO
        );
    }
    
    @Test
    void registrarRechazaHuespedInexistente() throws SQLException {
        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 11);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, 10L, entrada, salida, 2
                )
        );

        verifyNoInteractions(
                disponibilidadService,
                tipoHabitacionDAO,
                reservaDAO
        );
    }
    
    @Test
    void registrarRechazaHabitacionNoDisponible()
            throws SQLException {

        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 15);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new Huesped()));

        when(disponibilidadService.buscarDisponibles(
                entrada, salida, 2
        )).thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, 10L, entrada, salida, 2
                )
        );

        verifyNoInteractions(tipoHabitacionDAO, reservaDAO);
    }

    @Test
    void registrarRechazaHabitacionQueNoEstaEnLaListaDisponible()
            throws SQLException {

        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 15);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new Huesped()));

        when(disponibilidadService.buscarDisponibles(
                entrada, salida, 2
        )).thenReturn(List.of(crearHabitacion(20L, 1L)));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, 10L, entrada, salida, 2
                )
        );

        verifyNoInteractions(tipoHabitacionDAO, reservaDAO);
    }

    @Test
    void registrarRechazaTipoDeHabitacionInexistente()
            throws SQLException {

        LocalDate entrada = LocalDate.of(2026, 12, 10);
        LocalDate salida = LocalDate.of(2026, 12, 15);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new Huesped()));

        when(disponibilidadService.buscarDisponibles(
                entrada, salida, 2
        )).thenReturn(List.of(crearHabitacion(10L, 1L)));

        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.registrar(
                        1L, 10L, entrada, salida, 2
                )
        );

        verify(reservaDAO, never()).guardar(any());
    }

    @Test
    void buscarPorIdDevuelveReservaExistente() throws SQLException {
        Reserva reserva = crearReserva(1L, EstadoReserva.PENDIENTE);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));

        Optional<Reserva> resultado = reservaService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertSame(reserva, resultado.get());
    }

    @Test
    void buscarPorIdRechazaIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.buscarPorId(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.buscarPorId(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.buscarPorId(-1L)
        );

        verifyNoInteractions(reservaDAO);
    }

    @Test
    void listarTodosDevuelveReservas() throws SQLException {
        List<Reserva> reservas = List.of(
                crearReserva(1L, EstadoReserva.PENDIENTE),
                crearReserva(2L, EstadoReserva.CONFIRMADA)
        );

        when(reservaDAO.listarTodos()).thenReturn(reservas);

        List<Reserva> resultado = reservaService.listarTodos();

        assertEquals(2, resultado.size());
        assertSame(reservas, resultado);
    }

    @Test
    void confirmarCambiaEstadoDePendienteAConfirmada()
            throws SQLException {

        Reserva reserva = crearReserva(1L, EstadoReserva.PENDIENTE);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(reservaDAO.actualizar(reserva)).thenReturn(true);

        boolean resultado = reservaService.confirmar(1L);

        assertTrue(resultado);
        assertEquals(EstadoReserva.CONFIRMADA, reserva.getEstado());
        verify(reservaDAO).actualizar(reserva);
    }

    @Test
    void confirmarRechazaReservaQueNoEstaPendiente()
            throws SQLException {

        Reserva reserva = crearReserva(1L, EstadoReserva.CONFIRMADA);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.confirmar(1L)
        );

        verify(reservaDAO, never()).actualizar(any());
    }

    @Test
    void confirmarRechazaReservaInexistente() throws SQLException {
        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.confirmar(1L)
        );
    }

    @Test
    void cancelarReservaPendiente() throws SQLException {
        Reserva reserva = crearReserva(1L, EstadoReserva.PENDIENTE);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(reservaDAO.actualizar(reserva)).thenReturn(true);

        boolean resultado = reservaService.cancelar(1L);

        assertTrue(resultado);
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
        verify(reservaDAO).actualizar(reserva);
    }

    @Test
    void cancelarReservaConfirmada() throws SQLException {
        Reserva reserva = crearReserva(1L, EstadoReserva.CONFIRMADA);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));
        when(reservaDAO.actualizar(reserva)).thenReturn(true);

        boolean resultado = reservaService.cancelar(1L);

        assertTrue(resultado);
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
    }

    @Test
    void cancelarRechazaReservaEnCurso() throws SQLException {
        Reserva reserva = crearReserva(1L, EstadoReserva.EN_CURSO);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.cancelar(1L)
        );

        verify(reservaDAO, never()).actualizar(any());
    }

    @Test
    void cancelarRechazaReservaFinalizada() throws SQLException {
        Reserva reserva = crearReserva(1L, EstadoReserva.FINALIZADA);

        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.of(reserva));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.cancelar(1L)
        );

        verify(reservaDAO, never()).actualizar(any());
    }

    @Test
    void cancelarRechazaReservaInexistente() throws SQLException {
        when(reservaDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.cancelar(1L)
        );
    }

    @Test
    void confirmarYCancelarRechazanIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.confirmar(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reservaService.cancelar(0L)
        );

        verifyNoInteractions(reservaDAO);
    }

    private Habitacion crearHabitacion(Long id, Long tipoId) {
        Habitacion habitacion = new Habitacion();
        habitacion.setId(id);
        habitacion.setTipoId(tipoId);
        return habitacion;
    }

    private TipoHabitacion crearTipoHabitacion(String precio) {
        return new TipoHabitacion(
                "Doble",
                2,
                new BigDecimal(precio),
                "Habitación de prueba"
        );
    }

    private Reserva crearReserva(Long id, EstadoReserva estado) {
        Reserva reserva = new Reserva();
        reserva.setId(id);
        reserva.setEstado(estado);
        return reserva;
    }
}
