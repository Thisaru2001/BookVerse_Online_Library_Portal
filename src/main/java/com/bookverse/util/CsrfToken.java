package com.bookverse.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** The secret of a session that every form must send back. Written to forms by t:csrf. */
public final class CsrfToken {

    /** Name of the session attribute and of the form field. */
    private static final String NAME = "csrfToken";
    private static final int BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfToken() {
    }

    /** Gives a new session its token. */
    public static void create(HttpSession session) {
        byte[] token = new byte[BYTES];
        RANDOM.nextBytes(token);
        session.setAttribute(NAME, Base64.getUrlEncoder().withoutPadding().encodeToString(token));
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(NAME);
        String actual = request.getParameter(NAME);
        // isEqual takes the same time for every wrong token, so timing reveals nothing
        return expected != null && actual != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
