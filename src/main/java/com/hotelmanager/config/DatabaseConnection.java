package com.hotelmanager.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Provee conexiones JDBC usando configuración externa del entorno. */
public final class DatabaseConnection {
    private static final String URL_VARIABLE = "HOTEL_DB_URL";
    private static final String USER_VARIABLE = "HOTEL_DB_USER";
    private static final String PASSWORD_VARIABLE = "HOTEL_DB_PASSWORD";
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/hotel_manager"
            + "?serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    private static final Dotenv DOTENV = loadDotenv();

    private DatabaseConnection() {
    }

    /**
     * Abre una conexión nueva a MySQL.
     *
     * @throws SQLException si faltan credenciales, la URL no apunta a
     *                      {@code hotel_manager} o el servidor rechaza la conexión
     */
    public static Connection getConnection() throws SQLException {
        String url = getConfiguration(URL_VARIABLE);
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }
        String user = getConfiguration(USER_VARIABLE);
        String password = getConfiguration(PASSWORD_VARIABLE);

        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Configurá HOTEL_DB_USER y HOTEL_DB_PASSWORD en el entorno "
                    + "o en un archivo .env en la raíz del proyecto.");
        }
        if (!url.startsWith("jdbc:mysql://")) {
            throw new SQLException(URL_VARIABLE + " debe comenzar con jdbc:mysql://");
        }
        String database = databaseName(url);
        if (!"hotel_manager".equals(database)) {
            throw new SQLException(URL_VARIABLE
                    + " debe apuntar a la base hotel_manager. Revisá tu archivo .env.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String databaseName(String url) {
        String authorityAndPath = url.substring("jdbc:mysql://".length());
        int pathStart = authorityAndPath.indexOf('/');
        if (pathStart < 0) {
            return "";
        }
        String pathAndQuery = authorityAndPath.substring(pathStart + 1);
        return pathAndQuery.split("[?#]", 2)[0];
    }

    private static Dotenv loadDotenv() {
        Path directory = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        for (Path candidate = directory; candidate != null; candidate = candidate.getParent()) {
            if (Files.isRegularFile(candidate.resolve(".env"))) {
                return Dotenv.configure()
                        .directory(candidate.toString())
                        .ignoreIfMissing()
                        .load();
            }
        }
        return Dotenv.configure()
                .directory(directory.toString())
                .ignoreIfMissing()
                .load();
    }

    private static String getConfiguration(String variableName) {
        String systemValue = System.getenv(variableName);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String fileValue = DOTENV.get(variableName);
        return fileValue == null || fileValue.isBlank() ? null : fileValue;
    }
}
