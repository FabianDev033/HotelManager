
package com.hotelmanager.service;

import com.hotelmanager.model.dao.UsuarioDAO;
import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.model.enums.RolUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioDAO usuarioDAO;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(usuarioDAO);
    }

    @Test
    void autenticarDevuelveUsuarioConCredencialesCorrectas() throws SQLException {
        char[] password = "Password123".toCharArray();
        String hash = authService.generarPasswordHash(password);

        Usuario usuario = crearUsuario(hash);

        when(usuarioDAO.buscarPorUsername("marcos"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                authService.autenticar("marcos", password);

        assertTrue(resultado.isPresent());
        assertEquals("marcos", resultado.get().getUsername());
        assertNull(resultado.get().getPasswordHash());

        verify(usuarioDAO).buscarPorUsername("marcos");
    }

    @Test
    void autenticarRechazaUsuarioInexistente() throws SQLException {
        when(usuarioDAO.buscarPorUsername("inexistente"))
                .thenReturn(Optional.empty());

        Optional<Usuario> resultado =
                authService.autenticar(
                        "inexistente",
                        "Password123".toCharArray()
                );

        assertTrue(resultado.isEmpty());
        verify(usuarioDAO).buscarPorUsername("inexistente");
    }

    @Test
    void autenticarRechazaPasswordIncorrecta() throws SQLException {
        String hash = authService.generarPasswordHash(
                "Password123".toCharArray()
        );

        Usuario usuario = crearUsuario(hash);

        when(usuarioDAO.buscarPorUsername("marcos"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                authService.autenticar(
                        "marcos",
                        "PasswordIncorrecta".toCharArray()
                );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void autenticarRechazaUsernameNulo() throws SQLException {
        Optional<Usuario> resultado =
                authService.autenticar(null, "Password123".toCharArray());

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    void autenticarRechazaUsernameVacio() throws SQLException {
        Optional<Usuario> resultado =
                authService.autenticar("", "Password123".toCharArray());

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    void autenticarRechazaPasswordNula() throws SQLException {
        Optional<Usuario> resultado =
                authService.autenticar("marcos", null);

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    void autenticarRechazaPasswordVacia() throws SQLException {
        Optional<Usuario> resultado =
                authService.autenticar("marcos", new char[0]);

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    void autenticarNormalizaUsernameConTrim() throws SQLException {
        char[] password = "Password123".toCharArray();
        String hash = authService.generarPasswordHash(password);

        Usuario usuario = crearUsuario(hash);

        when(usuarioDAO.buscarPorUsername("marcos"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                authService.autenticar("  marcos  ", password);

        assertTrue(resultado.isPresent());
        verify(usuarioDAO).buscarPorUsername("marcos");
    }

    @Test
    void generarPasswordHashProduceFormatoEsperado() {
        String hash = authService.generarPasswordHash(
                "Password123".toCharArray()
        );

        String[] partes = hash.split("\\$");

        assertEquals(4, partes.length);
        assertEquals("pbkdf2", partes[0]);
        assertEquals("600000", partes[1]);
        assertFalse(partes[2].isBlank());
        assertFalse(partes[3].isBlank());
    }

    @Test
    void generarPasswordHashProduceHashesDiferentes() {
        char[] password = "Password123".toCharArray();

        String hash1 = authService.generarPasswordHash(password);
        String hash2 = authService.generarPasswordHash(password);

        assertNotEquals(hash1, hash2);
    }

    @Test
    void generarPasswordHashRechazaPasswordNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.generarPasswordHash(null)
        );
    }

    @Test
    void generarPasswordHashRechazaPasswordVacia() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.generarPasswordHash(new char[0])
        );
    }

    @Test
    void autenticarRechazaHashMalformado() throws SQLException {
        Usuario usuario = crearUsuario("hash-invalido");

        when(usuarioDAO.buscarPorUsername("marcos"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                authService.autenticar(
                        "marcos",
                        "Password123".toCharArray()
                );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void autenticarRechazaHashNulo() throws SQLException {
        Usuario usuario = crearUsuario(null);

        when(usuarioDAO.buscarPorUsername("marcos"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                authService.autenticar(
                        "marcos",
                        "Password123".toCharArray()
                );

        assertTrue(resultado.isEmpty());
    }

    private Usuario crearUsuario(String passwordHash) {
        Usuario usuario = new Usuario();

        usuario.setId(1L);
        usuario.setUsername("marcos");
        usuario.setPasswordHash(passwordHash);
        usuario.setRol(RolUsuario.ADMIN);

        return usuario;
    }
}
