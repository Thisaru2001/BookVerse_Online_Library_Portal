package com.bookverse.exception;

/** Signals missing or invalid application configuration. */
public class ConfigurationException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
