
package com.hotelmanager.config;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConnectionTest {

    @Test
    void opensARealMySqlConnection() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT 1")) {

            assertTrue(connection.isValid(5),
                    "La conexión JDBC debe seguir activa.");

            assertTrue(result.next(),
                    "MySQL debe responder a la consulta de verificación.");

            assertEquals(1, result.getInt(1));
        }
    }
}
