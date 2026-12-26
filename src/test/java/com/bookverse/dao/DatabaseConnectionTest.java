package com.bookverse.dao;

import com.bookverse.util.AppConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConnectionTest {

    private static final String URL_OVERRIDE = "bookverse.db.url";

    @AfterEach
    void clearOverride() {
        System.clearProperty(URL_OVERRIDE);
    }

    private static DatabaseConnection managerFor(String url) {
        System.setProperty(URL_OVERRIDE, url);
        return new DatabaseConnection(AppConfig.load());
    }

    @Test
    void providesWorkingConnections() throws SQLException {
        try (DatabaseConnection manager = managerFor("jdbc:h2:mem:unit-test");
             Connection connection = manager.getDataSource().getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT 6 * 7")) {
            assertTrue(manager.isAvailable());
            assertTrue(result.next());
            assertEquals(42, result.getInt(1));
        }
    }

    @Test
    void reportsUnavailableDatabase() {
        // IFEXISTS=TRUE makes H2 refuse to create the missing database
        try (DatabaseConnection manager = managerFor("jdbc:h2:mem:missing;IFEXISTS=TRUE")) {
            assertFalse(manager.isAvailable());
        }
    }
}
