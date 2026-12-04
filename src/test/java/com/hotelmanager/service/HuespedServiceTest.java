
package com.hotelmanager.service;

import com.hotelmanager.model.dao.HuespedDAO;
import com.hotelmanager.model.entity.Huesped;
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
class HuespedServiceTest {

    @Mock
    private HuespedDAO huespedDAO;

    private HuespedService huespedService;

    @BeforeEach
    void setUp() {
        huespedService = new HuespedService(huespedDAO);
    }

    @Test
    void registrarGuardaHuespedValidoYNormalizaDatos() throws SQLException {
        Huesped huesped = crearHuesped(
                "  Marcos ",
                " Coloma  ",
                " 12345678 ",
                " 2664000000 ",
                " marcos@email.com "
        );

        when(huespedDAO.buscarPorDocumento(" 12345678 "))
                .thenReturn(Optional.empty());

        Huesped resultado = huespedService.registrar(huesped);

        assertSame(huesped, resultado);
        assertEquals("Marcos", resultado.getNombre());
        assertEquals("Coloma", resultado.getApellido());
        assertEquals("12345678", resultado.getDocumento());
        assertEquals("2664000000", resultado.getTelefono());
        assertEquals("marcos@email.com", resultado.getEmail());

        verify(huespedDAO).guardar(huesped);
    }

    @Test
    void registrarConvierteCamposOpcionalesVaciosEnNull()
            throws SQLException {

        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", "  ", ""
        );

        when(huespedDAO.buscarPorDocumento("12345678"))
                .thenReturn(Optional.empty());

        huespedService.registrar(huesped);

        assertNull(huesped.getTelefono());
        assertNull(huesped.getEmail());
    }

    @Test
    void registrarPermiteCamposOpcionalesNulos() throws SQLException {
        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );

        when(huespedDAO.buscarPorDocumento("12345678"))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() -> huespedService.registrar(huesped));
        verify(huespedDAO).guardar(huesped);
    }

    @Test
    void registrarRechazaHuespedNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.registrar(null)
        );

        verifyNoInteractions(huespedDAO);
    }

    @Test
    void registrarRechazaNombreVacio() {
        Huesped huesped = crearHuesped(
                " ", "Coloma", "12345678", null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.registrar(huesped)
        );
    }

    @Test
    void registrarRechazaApellidoNulo() {
        Huesped huesped = crearHuesped(
                "Marcos", null, "12345678", null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.registrar(huesped)
        );
    }

    @Test
    void registrarRechazaDocumentoVacio() {
        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", " ", null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.registrar(huesped)
        );
    }

    @Test
    void registrarRechazaDocumentoDuplicado() throws SQLException {
        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );

        when(huespedDAO.buscarPorDocumento("12345678"))
                .thenReturn(Optional.of(crearHuesped(
                        "Otro", "Huesped", "12345678", null, null
                )));

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.registrar(huesped)
        );

        verify(huespedDAO, never()).guardar(any());
    }

    @Test
    void buscarPorIdDevuelveHuespedExistente() throws SQLException {
        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(huesped));

        Optional<Huesped> resultado = huespedService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertSame(huesped, resultado.get());
    }

    @Test
    void buscarPorIdRechazaIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.buscarPorId(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.buscarPorId(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.buscarPorId(-1L)
        );

        verifyNoInteractions(huespedDAO);
    }

    @Test
    void buscarPorDocumentoDevuelveHuespedExistente()
            throws SQLException {

        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );

        when(huespedDAO.buscarPorDocumento("12345678"))
                .thenReturn(Optional.of(huesped));

        Optional<Huesped> resultado =
                huespedService.buscarPorDocumento(" 12345678 ");

        assertTrue(resultado.isPresent());
        assertSame(huesped, resultado.get());
        verify(huespedDAO).buscarPorDocumento("12345678");
    }

    @Test
    void buscarPorDocumentoRechazaDocumentoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.buscarPorDocumento(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.buscarPorDocumento(" ")
        );
    }

    @Test
    void listarTodosDevuelveHuespedes() throws SQLException {
        List<Huesped> huespedes = List.of(
                crearHuesped("Marcos", "Coloma", "123", null, null),
                crearHuesped("Pedro", "Lopez", "456", null, null)
        );

        when(huespedDAO.listarTodos()).thenReturn(huespedes);

        List<Huesped> resultado = huespedService.listarTodos();

        assertEquals(2, resultado.size());
        assertSame(huespedes, resultado);
    }

    @Test
    void actualizarModificaHuespedExistente() throws SQLException {
        Huesped huesped = crearHuesped(
                " Marcos ", " Coloma ", "12345678", null, null
        );
        huesped.setId(1L);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(huesped));
        when(huespedDAO.buscarPorDocumento("12345678"))
                .thenReturn(Optional.of(huesped));
        when(huespedDAO.actualizar(huesped)).thenReturn(true);

        boolean resultado = huespedService.actualizar(huesped);

        assertTrue(resultado);
        assertEquals("Marcos", huesped.getNombre());
        assertEquals("Coloma", huesped.getApellido());
        verify(huespedDAO).actualizar(huesped);
    }

    @Test
    void actualizarDevuelveFalseSiHuespedNoExiste()
            throws SQLException {

        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );
        huesped.setId(1L);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.empty());

        assertFalse(huespedService.actualizar(huesped));

        verify(huespedDAO, never()).actualizar(any());
    }

    @Test
    void actualizarRechazaDocumentoDeOtroHuesped()
            throws SQLException {

        Huesped actual = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );
        actual.setId(1L);

        Huesped otro = crearHuesped(
                "Pedro", "Lopez", "87654321", null, null
        );
        otro.setId(2L);

        when(huespedDAO.buscarPorId(1L))
                .thenReturn(Optional.of(actual));
        when(huespedDAO.buscarPorDocumento("87654321"))
                .thenReturn(Optional.of(otro));

        Huesped modificado = crearHuesped(
                "Marcos", "Coloma", "87654321", null, null
        );
        modificado.setId(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.actualizar(modificado)
        );

        verify(huespedDAO, never()).actualizar(any());
    }

    @Test
    void actualizarRechazaIdInvalido() {
        Huesped huesped = crearHuesped(
                "Marcos", "Coloma", "12345678", null, null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> huespedService.actualizar(huesped)
        );
    }

    private Huesped crearHuesped(
            String nombre,
            String apellido,
            String documento,
            String telefono,
            String email) {

        return new Huesped(
                nombre, apellido, documento, telefono, email
        );
    }
}
