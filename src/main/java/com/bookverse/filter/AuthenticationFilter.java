package com.bookverse.filter;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.service.ServiceRegistry;
import com.bookverse.util.Flash;
import com.bookverse.util.UserSession;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Admits only logged-in users with an active account; sends others to the login page. Mapped
 * in web.xml to the protected routes only, so public pages and assets never pass it.
 */
public class AuthenticationFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        boolean expired = UserSession.hasExpired(request);
        if (reloadUser(request)) {
            chain.doFilter(request, response);
            return;
        }
        if (expired) {
            Flash.add(request, "Your session has expired. Please log in again.", true);
        }
        response.sendRedirect(request.getContextPath() + loginPath(request));
    }

    /** Reads the user again, so that a deactivation or change of role takes effect at once. */
    private boolean reloadUser(HttpServletRequest request) {
        MemberBean user = UserSession.currentUser(request);
        if (user == null) {
            return false;
        }
        ServiceRegistry services = (ServiceRegistry)
                getServletContext().getAttribute(ServiceRegistry.class.getName());
        try {
            UserSession.refresh(request, services.members().getMember(user, user.getId()));
            return true;
        } catch (AccessDeniedException e) {
            UserSession.logOut(request);
            return false;
        }
    }

    /** Remembers the requested page, unless it was a form submission that cannot be repeated. */
    private static String loginPath(HttpServletRequest request) {
        if (!"GET".equals(request.getMethod())) {
            return "/login";
        }
        String page = request.getServletPath()
                + (request.getPathInfo() == null ? "" : request.getPathInfo())
                + (request.getQueryString() == null ? "" : "?" + request.getQueryString());
        return "/login?next=" + URLEncoder.encode(page, StandardCharsets.UTF_8);
    }
}
