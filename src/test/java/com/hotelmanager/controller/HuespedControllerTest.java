package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.service.HuespedService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HuespedControllerTest {
    @Mock HuespedService service;
    @InjectMocks HuespedController controller;

    @Test void filtrarBuscaEnTodosLosCamposIgnorandoMayusculas() {
        Huesped ana = new Huesped("Ana", "Pérez", "ABC-123", "555", "ana@example.com");
        Huesped juan = new Huesped("Juan", "López", "987", "444", "juan@example.com");
        List<Huesped> data = List.of(ana, juan);
        assertEquals(List.of(ana), controller.filtrar(data, "  pÉREZ "));
        assertEquals(List.of(ana), controller.filtrar(data, "abc-123"));
        assertEquals(List.of(juan), controller.filtrar(data, "JUAN@EXAMPLE"));
        assertEquals(data, controller.filtrar(data, " "));
        assertThrows(UnsupportedOperationException.class, () -> controller.filtrar(data, null).clear());
    }

    @Test void guardarRegistraAltaYActualizaEdicion() throws Exception {
        Huesped nuevo = new Huesped("Ana", "Pérez", "123", "555", "a@b.com");
        Huesped existente = new Huesped("Juan", "López", "456", "444", "j@b.com");
        existente.setId(9L);
        when(service.registrar(nuevo)).thenReturn(nuevo);
        when(service.actualizar(existente)).thenReturn(true);
        AsyncResult<Huesped> alta = new AsyncResult<>();
        controller.guardar(nuevo, ignored -> {}, alta.success(), alta.failure());
        assertSame(nuevo, alta.awaitValue());
        AsyncResult<Huesped> edicion = new AsyncResult<>();
        controller.guardar(existente, ignored -> {}, edicion.success(), edicion.failure());
        assertSame(existente, edicion.awaitValue());
        verify(service).registrar(nuevo);
        verify(service).actualizar(existente);
    }

    @Test void actualizarInexistenteYErrorDeServicioLleganAlCallback() throws Exception {
        Huesped guest = new Huesped(); guest.setId(3L);
        when(service.actualizar(guest)).thenReturn(false);
        AsyncResult<Huesped> missing = new AsyncResult<>();
        controller.guardar(guest, ignored -> {}, missing.success(), missing.failure());
        assertEquals("No se encontró el huésped para actualizar.", missing.awaitError());
        when(service.eliminar(5L)).thenThrow(new SQLException("offline"));
        AsyncResult<Boolean> failure = new AsyncResult<>();
        controller.eliminar(5L, ignored -> {}, failure.success(), failure.failure());
        assertTrue(failure.awaitError().contains("Revisá la conexión"));
    }

    @Test void cargarNotificaInicioYFinYDevuelveListado() throws Exception {
        List<Huesped> guests = List.of(new Huesped("A", "B", "1", "2", "e"));
        when(service.listarTodos()).thenReturn(guests);
        List<Boolean> loading = new CopyOnWriteArrayList<>();
        AsyncResult<List<Huesped>> result = new AsyncResult<>();
        controller.cargar(loading::add, result.success(), result.failure());
        assertEquals(guests, result.awaitValue());
        assertEquals(List.of(true, false), loading);
    }
}
