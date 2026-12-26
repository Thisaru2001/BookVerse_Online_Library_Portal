package com.bookverse.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Collects validation messages by property name, keeping the first one per property.
 *
 * <p>The resulting map suits JSP pages, for example <code>${errors.title}</code>.
 */
public final class ValidationErrors {

    private static final String REQUIRED = "is required";

    private final Map<String, String> messages = new LinkedHashMap<>();

    /** Records the message unless the condition holds. */
    public void check(String property, boolean condition, String message) {
        if (!condition) {
            messages.putIfAbsent(property, message);
        }
    }

    public void requirePresent(String property, Object value) {
        check(property, value != null, REQUIRED);
    }

    public void requireText(String property, String value) {
        check(property, value != null && !value.isBlank(), REQUIRED);
    }

    /** Limits a text to the size of its database column; null is accepted. */
    public void maxLength(String property, String value, int max) {
        check(property, value == null || value.length() <= max,
                "must not be longer than " + max + " characters");
    }

    /** Requires a reference to a saved record, whose id is always positive. */
    public void requireId(String property, int id) {
        check(property, id > 0, REQUIRED);
    }

    /** Requires the exact name of one of the constants of an enum. */
    public <E extends Enum<E>> void requireConstant(String property, String value, Class<E> type) {
        E[] constants = type.getEnumConstants();
        check(property, Arrays.stream(constants).anyMatch(c -> c.name().equals(value)),
                "must be one of " + Arrays.toString(constants));
    }

    /** Returns a read-only view of the messages, in the order of the checks. */
    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(messages);
    }
}
