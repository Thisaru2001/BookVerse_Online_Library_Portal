package com.bookverse.exception;

/** Signals a request that the application's own pages would not send, such as a malformed id. */
public class BadRequestException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public BadRequestException(String message) {
        super(message);
    }
}
