package com.bookverse.exception;

/** Signals that a unique constraint rejected a value that already exists. */
public class DuplicateKeyException extends DataAccessException {

    private static final long serialVersionUID = 1L;

    public DuplicateKeyException(String message, Throwable cause) {
        super(message, cause);
    }
}
