package com.bookverse.dao;

import com.bookverse.util.AppConfig;
import org.h2.jdbcx.JdbcConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Owns the pooled H2 {@link DataSource} shared by all DAOs.
 *
 * <p>{@code javax.sql} is part of Java SE. It was not renamed to {@code jakarta.*},
 * so using it here does not mix the two enterprise namespaces.
 */
public final class DatabaseManager implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseManager.class);
    private static final int VALIDATION_TIMEOUT_SECONDS = 2;

    private final JdbcConnectionPool pool;

    public DatabaseManager(AppConfig config) {
        // Connections are opened lazily, on first use
        pool = JdbcConnectionPool.create(
                config.get("db.url"), config.get("db.username"), config.get("db.password"));
        pool.setMaxConnections(config.getInt("db.pool.maxSize"));
    }

    public DataSource getDataSource() {
        return pool;
    }

    /** Tells whether a working connection can currently be obtained. */
    public boolean isAvailable() {
        try (Connection connection = pool.getConnection()) {
            return connection.isValid(VALIDATION_TIMEOUT_SECONDS);
        } catch (SQLException e) {
            LOG.error("Database is not available: {}", e.getMessage());
            return false;
        }
    }

    /** Closes the pool; H2 closes the database along with its last connection. */
    @Override
    public void close() {
        pool.dispose();
    }
}
