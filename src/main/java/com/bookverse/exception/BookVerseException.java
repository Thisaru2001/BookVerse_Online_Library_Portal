package com.bookverse.exception;

/** Base type of all application-specific exceptions. */
public class BookVerseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BookVerseException(String message) {
        super(message);
    }

    public BookVerseException(String message, Throwable cause) {
        super(message, cause);
    }
}
