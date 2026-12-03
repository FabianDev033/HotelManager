package com.hotelmanager.service;

import com.hotelmanager.model.dao.UsuarioDAO;
import com.hotelmanager.model.entity.Usuario;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

public class AuthService {

    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private final UsuarioDAO usuarioDAO;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = Objects.requireNonNull(usuarioDAO);
    }

    public Optional<Usuario> autenticar(String username, char[] password)
            throws java.sql.SQLException {

        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            return Optional.empty();
        }

        Optional<Usuario> resultado =
                usuarioDAO.buscarPorUsername(username.trim());

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = resultado.get();

        if (!verificarPassword(password, usuario.getPasswordHash())) {
            return Optional.empty();
        }

        // No exponemos el hash en el objeto devuelto.
        usuario.setPasswordHash(null);

        return Optional.of(usuario);
    }

    public String generarPasswordHash(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                    "La contraseña no puede estar vacía."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);

        byte[] hash = derivarHash(password, salt, ITERATIONS);

        return "pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verificarPassword(char[] password, String passwordHash) {
        if (passwordHash == null) {
            return false;
        }

        try {
            String[] partes = passwordHash.split("\\$", -1);

            if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
                return false;
            }

            int iterations = Integer.parseInt(partes[1]);

            if (iterations != ITERATIONS) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashAlmacenado = Base64.getDecoder().decode(partes[3]);

            if (salt.length != SALT_LENGTH
                    || hashAlmacenado.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] hashCalculado =
                    derivarHash(password, salt, iterations);

            return MessageDigest.isEqual(hashAlmacenado, hashCalculado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] derivarHash(
            char[] password,
            byte[] salt,
            int iterations) {

        PBEKeySpec spec =
                new PBEKeySpec(password, salt, iterations, KEY_LENGTH);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "No se pudo procesar la contraseña.",
                    e
            );
        } finally {
            spec.clearPassword();
        }
    }
}