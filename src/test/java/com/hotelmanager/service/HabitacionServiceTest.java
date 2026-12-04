
package com.hotelmanager.service;

import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitacionServiceTest {

    @Mock
    private HabitacionDAO habitacionDAO;

    @Mock
    private TipoHabitacionDAO tipoHabitacionDAO;

    private HabitacionService habitacionService;

    @BeforeEach
    void setUp() {
        habitacionService = new HabitacionService(
                habitacionDAO,
                tipoHabitacionDAO
        );
    }

    @Test
    void registrarGuardaHabitacionValida() throws SQLException {
        Habitacion habitacion = crearHabitacion(101, 1, 1L);

        when(habitacionDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new TipoHabitacion()));

        Habitacion resultado = habitacionService.registrar(habitacion);

        assertSame(habitacion, resultado);
        verify(habitacionDAO).guardar(habitacion);
    }

    @Test
    void registrarRechazaHabitacionNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(null)
        );

        verifyNoInteractions(habitacionDAO, tipoHabitacionDAO);
    }

    @Test
    void registrarRechazaNumeroInvalido() {
        Habitacion habitacion = crearHabitacion(0, 1, 1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(habitacion)
        );
    }

    @Test
    void registrarRechazaPisoInvalido() {
        Habitacion habitacion = crearHabitacion(101, -1, 1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(habitacion)
        );
    }

    @Test
    void registrarRechazaTipoIdInvalido() {
        Habitacion habitacion = crearHabitacion(101, 1, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(habitacion)
        );
    }

    @Test
    void registrarRechazaEstadoNulo() {
        Habitacion habitacion = crearHabitacion(101, 1, 1L);
        habitacion.setEstado(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(habitacion)
        );
    }

    @Test
    void registrarRechazaNumeroDuplicado() throws SQLException {
        Habitacion existente = crearHabitacion(101, 1, 1L);
        existente.setId(1L);

        Habitacion nueva = crearHabitacion(101, 2, 1L);

        when(habitacionDAO.listarTodos()).thenReturn(List.of(existente));

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(nueva)
        );

        verify(habitacionDAO, never()).guardar(any());
    }

    @Test
    void registrarRechazaTipoInexistente() throws SQLException {
        Habitacion habitacion = crearHabitacion(101, 1, 1L);

        when(habitacionDAO.listarTodos()).thenReturn(List.of());
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.registrar(habitacion)
        );

        verify(habitacionDAO, never()).guardar(any());
    }

    @Test
    void buscarPorIdDevuelveHabitacionExistente() throws SQLException {
        Habitacion habitacion = crearHabitacion(101, 1, 1L);
        habitacion.setId(1L);

        when(habitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(habitacion));

        Optional<Habitacion> resultado =
                habitacionService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertSame(habitacion, resultado.get());
    }

    @Test
    void buscarPorIdRechazaIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.buscarPorId(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.buscarPorId(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.buscarPorId(-1L)
        );

        verifyNoInteractions(habitacionDAO);
    }

    @Test
    void listarTodosDevuelveHabitaciones() throws SQLException {
        List<Habitacion> habitaciones = List.of(
                crearHabitacion(101, 1, 1L),
                crearHabitacion(102, 1, 1L)
        );

        when(habitacionDAO.listarTodos()).thenReturn(habitaciones);

        List<Habitacion> resultado = habitacionService.listarTodos();

        assertEquals(2, resultado.size());
        assertSame(habitaciones, resultado);
    }

    @Test
    void actualizarModificaHabitacionExistente() throws SQLException {
        Habitacion habitacion = crearHabitacion(101, 2, 1L);
        habitacion.setId(1L);

        when(habitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(habitacion));
        when(habitacionDAO.listarTodos()).thenReturn(List.of(habitacion));
        when(tipoHabitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(new TipoHabitacion()));
        when(habitacionDAO.actualizar(habitacion)).thenReturn(true);

        boolean resultado = habitacionService.actualizar(habitacion);

        assertTrue(resultado);
        verify(habitacionDAO).actualizar(habitacion);
    }

    @Test
    void actualizarDevuelveFalseSiHabitacionNoExiste()
            throws SQLException {

        Habitacion habitacion = crearHabitacion(101, 1, 1L);
        habitacion.setId(1L);

        when(habitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertFalse(habitacionService.actualizar(habitacion));

        verify(habitacionDAO, never()).actualizar(any());
    }

    @Test
    void actualizarRechazaNumeroDeOtraHabitacion()
            throws SQLException {

        Habitacion existente = crearHabitacion(101, 1, 1L);
        existente.setId(1L);

        Habitacion otra = crearHabitacion(102, 1, 1L);
        otra.setId(2L);

        when(habitacionDAO.buscarPorId(1L))
                .thenReturn(Optional.of(existente));
        when(habitacionDAO.listarTodos())
                .thenReturn(List.of(existente, otra));

        Habitacion modificada = crearHabitacion(102, 2, 1L);
        modificada.setId(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.actualizar(modificada)
        );

        verify(habitacionDAO, never()).actualizar(any());
    }

    @Test
    void actualizarRechazaIdInvalido() {
        Habitacion habitacion = crearHabitacion(101, 1, 1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> habitacionService.actualizar(habitacion)
        );
    }

    private Habitacion crearHabitacion(
            Integer numero, Integer piso, Long tipoId) {

        return new Habitacion(
                numero,
                piso,
                tipoId,
                EstadoHabitacion.DISPONIBLE
        );
    }
}
