package com.bookverse.util;

/** Prevents open redirects: links to this site that send visitors on to another one. */
public final class SafeRedirect {

    private SafeRedirect() {
    }

    /**
     * Returns the target if it is a path inside this application, otherwise the fallback.
     * Browsers treat "//host" and "/\host" as links to another host.
     */
    public static String localPathOr(String target, String fallback) {
        boolean local = target != null
                && target.startsWith("/")
                && !target.startsWith("//")
                && target.indexOf('\\') < 0
                && target.chars().noneMatch(Character::isISOControl);
        return local ? target : fallback;
    }
}
