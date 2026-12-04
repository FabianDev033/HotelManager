package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.service.HabitacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitacionControllerTest {
    @Mock HabitacionService service;
    @Mock TipoHabitacionDAO tipoDAO;
    @InjectMocks HabitacionController controller;

    private Habitacion room(int n, long type, EstadoHabitacion state) {
        return new Habitacion(n, 1, type, state);
    }

    @Test void filtrarCombinaTextoTipoYEstado() {
        TipoHabitacion suite = new TipoHabitacion("Suite", 2, null, null); suite.setId(1L);
        TipoHabitacion doble = new TipoHabitacion("Doble", 2, null, null); doble.setId(2L);
        var r1 = new HabitacionController.RoomRow(room(101, 1, EstadoHabitacion.DISPONIBLE), suite);
        var r2 = new HabitacionController.RoomRow(room(202, 2, EstadoHabitacion.OCUPADA), doble);
        var rows = List.of(r1, r2);
        assertEquals(List.of(r1), controller.filtrar(rows, " suite ", null, null));
        assertEquals(List.of(r2), controller.filtrar(rows, "20", 2L, EstadoHabitacion.OCUPADA));
        assertTrue(controller.filtrar(rows, null, 99L, null).isEmpty());
        assertEquals("Tipo 7", new HabitacionController.RoomRow(room(7, 7, EstadoHabitacion.LIMPIEZA), null).tipoNombre());
    }

    @Test void cargarEnriqueceConTipoYNotificaLoading() throws Exception {
        Habitacion room = room(101, 4, EstadoHabitacion.DISPONIBLE);
        TipoHabitacion type = new TipoHabitacion("Suite", 3, null, null); type.setId(4L);
        when(service.listarTodos()).thenReturn(List.of(room)); when(tipoDAO.listarTodos()).thenReturn(List.of(type));
        List<Boolean> loading = new CopyOnWriteArrayList<>(); AsyncResult<HabitacionController.RoomSnapshot> result = new AsyncResult<>();
        controller.cargar(loading::add, result.success(), result.failure());
        var snapshot = result.awaitValue();
        assertSame(room, snapshot.habitaciones().get(0).habitacion());
        assertSame(type, snapshot.habitaciones().get(0).tipo()); assertEquals(List.of(true, false), loading);
    }

    @Test void guardarAltaActualizacionYActualizacionFallida() throws Exception {
        Habitacion fresh = room(1, 1, EstadoHabitacion.DISPONIBLE);
        Habitacion old = room(2, 1, EstadoHabitacion.OCUPADA); old.setId(2L);
        when(service.registrar(fresh)).thenReturn(fresh); when(service.actualizar(old)).thenReturn(true);
        AsyncResult<Habitacion> a = new AsyncResult<>(); controller.guardar(fresh, x -> {}, a.success(), a.failure()); assertSame(fresh, a.awaitValue());
        AsyncResult<Habitacion> b = new AsyncResult<>(); controller.guardar(old, x -> {}, b.success(), b.failure()); assertSame(old, b.awaitValue());
        Habitacion missing = room(3, 1, EstadoHabitacion.DISPONIBLE); missing.setId(8L); when(service.actualizar(missing)).thenReturn(false);
        AsyncResult<Habitacion> c = new AsyncResult<>(); controller.guardar(missing, x -> {}, c.success(), c.failure());
        assertEquals("No se encontró la habitación para actualizar.", c.awaitError());
    }
}
