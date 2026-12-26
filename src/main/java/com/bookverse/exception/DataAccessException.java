package com.bookverse.exception;

/** Signals that a database operation failed. */
public class DataAccessException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
