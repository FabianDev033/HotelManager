package com.hotelmanager.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Provee conexiones JDBC usando configuración externa del entorno. */
public final class DatabaseConnection {
    private static final String URL_VARIABLE = "HOTEL_DB_URL";
    private static final String USER_VARIABLE = "HOTEL_DB_USER";
    private static final String PASSWORD_VARIABLE = "HOTEL_DB_PASSWORD";
    private static final Dotenv DOTENV = Dotenv.configure()
            .directory(System.getProperty("user.dir"))
            .ignoreIfMissing()
            .load();

    private DatabaseConnection() {
    }

    /**
     * Abre una conexión nueva a MySQL.
     *
     * @throws SQLException si falta configuración, la URL no es MySQL o el
     *                      servidor rechaza la conexión
     */
    public static Connection getConnection() throws SQLException {
        String url = getConfiguration(URL_VARIABLE);
        String user = getConfiguration(USER_VARIABLE);
        String password = getConfiguration(PASSWORD_VARIABLE);

        List<String> missingVariables = new ArrayList<>();
        addIfMissing(missingVariables, URL_VARIABLE, url);
        addIfMissing(missingVariables, USER_VARIABLE, user);
        addIfMissing(missingVariables, PASSWORD_VARIABLE, password);

        if (!missingVariables.isEmpty()) {
            throw new SQLException("Faltan variables de entorno requeridas: "
                    + String.join(", ", missingVariables));
        }
        if (!url.startsWith("jdbc:mysql://")) {
            throw new SQLException(URL_VARIABLE + " debe comenzar con jdbc:mysql://");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static void addIfMissing(List<String> missingVariables, String name, String value) {
        if (value == null || value.isBlank()) {
            missingVariables.add(name);
        }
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
