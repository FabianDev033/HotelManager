package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.service.AuthService;

import javax.swing.SwingWorker;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/** Coordinates sign-in without blocking Swing's event thread. */
public final class LoginController {
    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = Objects.requireNonNull(authService);
    }

    public void autenticar(
            String username,
            char[] password,
            Consumer<Boolean> onLoading,
            Consumer<LoginResult> onResult) {

        Objects.requireNonNull(onLoading);
        Objects.requireNonNull(onResult);

        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            onResult.accept(new LoginResult(null, "Completá usuario y contraseña."));
            return;
        }

        onLoading.accept(true);
        SwingWorker<Optional<Usuario>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<Usuario> doInBackground() throws SQLException {
                return authService.autenticar(username, password);
            }

            @Override
            protected void done() {
                Arrays.fill(password, '\0');
                onLoading.accept(false);
                try {
                    Optional<Usuario> usuario = get();
                    if (usuario.isPresent()) {
                        onResult.accept(new LoginResult(usuario.get(), null));
                    } else {
                        onResult.accept(new LoginResult(null,
                                "Usuario o contraseña incorrectos."));
                    }
                } catch (Exception exception) {
                    onResult.accept(new LoginResult(null,
                            "No se pudo iniciar sesión. Revisá la conexión con la base de datos."));
                }
            }
        };
        worker.execute();
    }

    public record LoginResult(Usuario usuario, String mensajeError) {
        public boolean exitoso() {
            return usuario != null;
        }
    }
}
