package com.bookverse.dao;

import com.bookverse.exception.DataAccessException;
import com.bookverse.exception.DuplicateKeyException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * Runs several repository calls as one transaction.
 *
 * <p>The transaction's connection is bound to the current thread. Repository calls made
 * inside {@link #inTransaction} find and share it, so services need no JDBC code.
 */
public final class TransactionManager {

    private static final String UNIQUE_VIOLATION = "23505";

    private final DatabaseConnection database;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public TransactionManager(DatabaseConnection database) {
        this.database = database;
    }

    /** Work that needs a JDBC connection. */
    @FunctionalInterface
    public interface ConnectionWork<T> {
        T run(Connection connection) throws SQLException;
    }

    /**
     * Commits if the work succeeds and rolls everything back if it throws.
     * A nested call joins the surrounding transaction.
     */
    public <T> T inTransaction(Supplier<T> work) {
        if (current.get() != null) {
            return work.get();
        }
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            current.set(connection);
            boolean committed = false;
            try {
                T result = work.get();
                connection.commit();
                committed = true;
                return result;
            } finally {
                current.remove();
                if (!committed) {
                    connection.rollback();
                }
                // The connection goes back to the pool, so restore its default
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Variant for work without a result. */
    public void runInTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    /** Runs work on the current transaction's connection, or on a new one outside a transaction. */
    <T> T withConnection(ConnectionWork<T> work) {
        try {
            Connection bound = current.get();
            if (bound != null) {
                return work.run(bound);
            }
            try (Connection connection = database.getConnection()) {
                return work.run(connection);
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    private static DataAccessException translate(SQLException e) {
        // The driver's message may quote stored values, so it stays in the cause
        return UNIQUE_VIOLATION.equals(e.getSQLState())
                ? new DuplicateKeyException("A unique value already exists", e)
                : new DataAccessException("Database operation failed", e);
    }
}
