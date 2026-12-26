package com.bookverse.exception;

/** Signals that a library rule forbids an operation. The message is suitable for users. */
public class BusinessRuleException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
