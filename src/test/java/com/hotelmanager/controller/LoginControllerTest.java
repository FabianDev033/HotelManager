package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.model.enums.RolUsuario;
import com.hotelmanager.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {
    @Mock AuthService auth; @InjectMocks LoginController controller;

    @Test void entradasInvalidasNoLlamanAlServicioYLimpianPassword() {
        char[] password="secret".toCharArray(); var result=new java.util.concurrent.atomic.AtomicReference<LoginController.LoginResult>();
        var loading=new CopyOnWriteArrayList<Boolean>(); controller.autenticar(" ",password,loading::add,result::set);
        assertFalse(result.get().exitoso()); assertEquals("Completá usuario y contraseña.",result.get().mensajeError());
        assertArrayEquals(new char[6],password); assertTrue(loading.isEmpty()); verifyNoInteractions(auth);
    }

    @Test void loginExitosoYCredencialesRechazadas() throws Exception {
        Usuario user=new Usuario("admin","hash",RolUsuario.ADMIN); when(auth.autenticar(eq("admin"), any(char[].class))).thenReturn(Optional.of(user));
        char[] password="secret".toCharArray(); var loading=new CopyOnWriteArrayList<Boolean>(); var result=new java.util.concurrent.atomic.AtomicReference<LoginController.LoginResult>();
        var done=new java.util.concurrent.CountDownLatch(1); controller.autenticar("admin",password,loading::add,value->{result.set(value);done.countDown();});
        assertTrue(done.await(5,java.util.concurrent.TimeUnit.SECONDS)); assertSame(user,result.get().usuario()); assertTrue(result.get().exitoso());
        assertArrayEquals(new char[6],password); assertEquals(java.util.List.of(true,false),loading);
        when(auth.autenticar(eq("bad"),any(char[].class))).thenReturn(Optional.empty());
        var rejected=new java.util.concurrent.atomic.AtomicReference<LoginController.LoginResult>(); var latch=new java.util.concurrent.CountDownLatch(1);
        controller.autenticar("bad","pw".toCharArray(),x->{},value->{rejected.set(value);latch.countDown();});
        assertTrue(latch.await(5,java.util.concurrent.TimeUnit.SECONDS)); assertEquals("Usuario o contraseña incorrectos.",rejected.get().mensajeError());
    }

    @Test void errorDeAutenticacionDevuelveMensajeGenerico() throws Exception {
        when(auth.autenticar(eq("admin"),any(char[].class))).thenThrow(new SQLException("offline"));
        var result=new java.util.concurrent.atomic.AtomicReference<LoginController.LoginResult>(); var latch=new java.util.concurrent.CountDownLatch(1);
        controller.autenticar("admin","pw".toCharArray(),x->{},value->{result.set(value);latch.countDown();});
        assertTrue(latch.await(5,java.util.concurrent.TimeUnit.SECONDS)); assertFalse(result.get().exitoso());
        assertTrue(result.get().mensajeError().contains("Revisá la conexión"));
    }
}
