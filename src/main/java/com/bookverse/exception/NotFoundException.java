package com.bookverse.exception;

/** Signals that a requested record does not exist. The message is suitable for users. */
public class NotFoundException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
