package com.bookverse.util;

/** Escaping for tag handlers written in Java, which cannot use c:out. */
public final class Html {

    private Html() {
    }

    /** Escapes text for HTML content and quoted attribute values; null becomes empty. */
    public static String escape(Object text) {
        if (text == null) {
            return "";
        }
        return text.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&#034;").replace("'", "&#039;");
    }
}
