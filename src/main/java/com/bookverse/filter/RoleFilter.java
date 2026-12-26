package com.bookverse.filter;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.model.UserRole;
import com.bookverse.service.ServiceRegistry;
import com.bookverse.util.UserSession;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Admits only users with one of the roles in the init parameter {@code roles}. Declared in
 * web.xml for the member area, the administration area and the profile page.
 */
public class RoleFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    private transient Set<String> admittedRoles;

    @Override
    public void init() {
        // Fails at startup if the parameter is missing or misspelt
        admittedRoles = Arrays.stream(getInitParameter("roles").split(","))
                .map(name -> UserRole.valueOf(name.strip()).name())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        // Protected pages must not reappear with the Back button after logging out
        response.setHeader("Cache-Control", "no-store");

        MemberBean user = reload(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + loginPath(request));
        } else if (admittedRoles.contains(user.getRole())) {
            chain.doFilter(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    /** Reads the user again, so that a deactivation or change of role takes effect at once. */
    private MemberBean reload(HttpServletRequest request) {
        MemberBean user = UserSession.currentUser(request);
        if (user == null) {
            return null;
        }
        ServiceRegistry services = (ServiceRegistry)
                getServletContext().getAttribute(ServiceRegistry.class.getName());
        try {
            MemberBean current = services.members().getMember(user, user.getId());
            UserSession.refresh(request, current);
            return current;
        } catch (AccessDeniedException e) {
            UserSession.logOut(request);
            return null;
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
