package com.bookverse.tags;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;

/**
 * EL functions for the views, declared in bookverse.tld. The JSTL formatting tags do not
 * support {@code java.time}, which the beans use.
 */
public final class Functions {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private Functions() {
    }

    /** Formats a date, for example "5 Jan 2026"; null gives an empty text. */
    public static String date(TemporalAccessor value) {
        return value == null ? "" : DATE.format(value);
    }

    /** Formats a date with its time, for example "5 Jan 2026, 14:30". */
    public static String dateTime(TemporalAccessor value) {
        return value == null ? "" : DATE_TIME.format(value);
    }

    /** Turns the name of an enum constant into a label: "NEW_ARRIVAL" becomes "New arrival". */
    public static String label(Object constant) {
        if (constant == null || constant.toString().isEmpty()) {
            return "";
        }
        String text = constant.toString().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
