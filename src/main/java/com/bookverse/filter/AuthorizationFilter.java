package com.bookverse.filter;

import com.bookverse.beans.MemberBean;
import com.bookverse.model.UserRole;
import com.bookverse.util.UserSession;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Admits only users with the role in the init parameter {@code role}; others get status 403.
 * Declared in web.xml once per area, always after {@link AuthenticationFilter}.
 */
public class AuthorizationFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(AuthorizationFilter.class);

    private String requiredRole;

    @Override
    public void init() {
        // Fails at startup if the parameter is missing or misspelt
        requiredRole = UserRole.valueOf(getInitParameter("role")).name();
    }

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        MemberBean user = UserSession.currentUser(request);
        if (user != null && requiredRole.equals(user.getRole())) {
            chain.doFilter(request, response);
            return;
        }
        LOG.atWarn()
                .addKeyValue("userId", user == null ? "-" : user.getId())
                .addKeyValue("path", request.getRequestURI())
                .log("Access denied");
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
    }
}
