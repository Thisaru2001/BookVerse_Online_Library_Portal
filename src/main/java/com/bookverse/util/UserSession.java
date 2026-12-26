package com.bookverse.util;

import com.bookverse.beans.MemberBean;
import com.bookverse.model.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** The logged-in user, kept in the HTTP session without the password hash. */
public final class UserSession {

    /** Session attribute, read by pages as <code>${sessionScope.currentUser}</code>. */
    private static final String CURRENT_USER = "currentUser";

    private UserSession() {
    }

    /** Returns the logged-in user, or null. */
    public static MemberBean currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (MemberBean) session.getAttribute(CURRENT_USER);
    }

    /**
     * Starts a new session for the user. The old one is discarded, so that a session id
     * planted before the login is worthless afterwards (session fixation).
     */
    public static void logIn(HttpServletRequest request, MemberBean user) {
        logOut(request);
        request.getSession().setAttribute(CURRENT_USER, user);
    }

    /** Replaces the stored user by a more recent copy. */
    public static void refresh(HttpServletRequest request, MemberBean user) {
        request.getSession().setAttribute(CURRENT_USER, user);
    }

    public static void logOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /** Tells whether the browser sent the id of a session that no longer exists. */
    public static boolean hasExpired(HttpServletRequest request) {
        return request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid();
    }

    /** Returns the start page for the user's role. */
    public static String homePathOf(MemberBean user) {
        return UserRole.ADMIN.name().equals(user.getRole()) ? "/admin/dashboard" : "/dashboard";
    }
}
