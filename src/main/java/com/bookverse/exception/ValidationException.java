package com.bookverse.exception;

import java.util.LinkedHashMap;
import java.util.Map;

/** Signals invalid input; carries messages by property name for display next to form fields. */
public class ValidationException extends BookVerseException {

    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Invalid input: " + errors);
        this.errors = new LinkedHashMap<>(errors);
    }

    public Map<String, String> getErrors() {
        return Map.copyOf(errors);
    }
}
