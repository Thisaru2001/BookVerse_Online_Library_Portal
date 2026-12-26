package com.bookverse.exception;

/** Signals that the acting user is not allowed to perform an operation. */
public class AccessDeniedException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super(message);
    }
}
