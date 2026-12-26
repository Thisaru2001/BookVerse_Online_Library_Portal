package com.bookverse.util;

import com.bookverse.beans.FlashMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** A message for the next page, kept in the session during a redirect and shown once. */
public final class Flash {

    private static final String ATTRIBUTE = "flash";

    private Flash() {
    }

    public static void add(HttpServletRequest request, String message, boolean error) {
        request.getSession().setAttribute(ATTRIBUTE, new FlashMessage(message, error));
    }

    /** Moves the message from the session to the request, where the layout displays it. */
    public static void moveToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(ATTRIBUTE) != null) {
            request.setAttribute(ATTRIBUTE, session.getAttribute(ATTRIBUTE));
            session.removeAttribute(ATTRIBUTE);
        }
    }
}
