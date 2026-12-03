
package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceTest {

    @Mock
    private HabitacionDAO habitacionDAO;

    @Mock
    private ReservaDAO reservaDAO;

    @Mock
    private TipoHabitacionDAO tipoHabitacionDAO;

    private DisponibilidadService disponibilidadService;

    private final LocalDate entrada = LocalDate.of(2026, 12, 10);
    private final LocalDate salida = LocalDate.of(2026, 12, 15);

    @BeforeEach
    void setUp() {
        disponibilidadService = new DisponibilidadService(
                habitacionDAO,
                reservaDAO,
                tipoHabitacionDAO
        );
    }

    @Test
    void buscarDisponiblesDevuelveHabitacionDisponible()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(2)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertEquals(1, resultado.size());
        assertSame(habitacion, resultado.get(0));
    }

    @Test
    void buscarDisponiblesExcluyeHabitacionesEnMantenimientoYLimpieza()
            throws SQLException {

        Habitacion mantenimiento = crearHabitacion(
                1L, 1L, EstadoHabitacion.MANTENIMIENTO
        );
        Habitacion limpieza = crearHabitacion(
                2L, 1L, EstadoHabitacion.LIMPIEZA
        );
        Habitacion sinEstado = crearHabitacion(3L, 1L, null);

        when(habitacionDAO.listarTodos())
                .thenReturn(List.of(mantenimiento, limpieza, sinEstado));
        when(reservaDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(4)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarDisponiblesExcluyeHabitacionesSinCapacidadSuficiente()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(1)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarDisponiblesExcluyeHabitacionesConTipoInexistente()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L)).thenReturn(Optional.empty());

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarDisponiblesExcluyeHabitacionesConReservasSuperpuestas()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        Reserva reserva = crearReserva(
                1L, EstadoReserva.CONFIRMADA,
                LocalDate.of(2026, 12, 12),
                LocalDate.of(2026, 12, 18)
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of(reserva));
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(2)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarDisponiblesIgnoraReservasCanceladas()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        Reserva reserva = crearReserva(
                1L, EstadoReserva.CANCELADA, entrada, salida
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of(reserva));
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(2)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertEquals(1, resultado.size());
    }

    @Test
    void buscarDisponiblesPermiteReservasConSalidaElDiaDeEntrada()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(
                1L, 1L, EstadoHabitacion.DISPONIBLE
        );

        Reserva reserva = crearReserva(
                1L, EstadoReserva.CONFIRMADA,
                LocalDate.of(2026, 12, 5),
                entrada
        );

        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(reservaDAO.listarTodos()).thenReturn(List.of(reserva));
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(crearTipoHabitacion(2)));

        List<Habitacion> resultado =
                disponibilidadService.buscarDisponibles(entrada, salida, 2);

        assertEquals(1, resultado.size());
    }

    @Test
    void buscarDisponiblesRechazaFechasNulas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(null, salida, 2)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(entrada, null, 2)
        );
    }

    @Test
    void buscarDisponiblesRechazaSalidaAnteriorOIgualAEntrada() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(entrada, entrada, 2)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(
                        salida, entrada, 2
                )
        );
    }

    @Test
    void buscarDisponiblesRechazaCantidadDePersonasInvalida() {
        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(entrada, salida, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(entrada, salida, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> disponibilidadService.buscarDisponibles(entrada, salida, -1)
        );
    }

    private Habitacion crearHabitacion(
            Long id, Long tipoId, EstadoHabitacion estado) {

        Habitacion habitacion = new Habitacion();
        habitacion.setId(id);
        habitacion.setTipoId(tipoId);
        habitacion.setEstado(estado);
        return habitacion;
    }

    private TipoHabitacion crearTipoHabitacion(Integer capacidad) {
        TipoHabitacion tipo = new TipoHabitacion();
        tipo.setCapacidad(capacidad);
        return tipo;
    }

    private Reserva crearReserva(
            Long habitacionId,
            EstadoReserva estado,
            LocalDate fechaEntrada,
            LocalDate fechaSalida) {

        Reserva reserva = new Reserva();
        reserva.setHabitacionId(habitacionId);
        reserva.setEstado(estado);
        reserva.setFechaEntrada(fechaEntrada);
        reserva.setFechaSalida(fechaSalida);
        return reserva;
    }
}
