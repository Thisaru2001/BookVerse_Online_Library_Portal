package com.bookverse.filter;

import com.bookverse.util.CsrfToken;
import com.bookverse.util.Flash;
import com.bookverse.util.UserSession;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

/**
 * Prevents cross-site request forgery: a request that may change something must contain the
 * token of the session. Another site can make a browser send a form, but not read the token.
 */
public class CsrfFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(CsrfFilter.class);

    /** Methods that only read. All others are checked. */
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        if (SAFE_METHODS.contains(request.getMethod()) || CsrfToken.isValid(request)) {
            chain.doFilter(request, response);
        } else if (UserSession.hasExpired(request)) {
            // An honest user whose form, for example the login, was open for too long
            Flash.add(request, "Your session has expired. Please try again.", true);
            response.sendRedirect(request.getContextPath() + "/login");
        } else {
            LOG.atWarn().addKeyValue("path", request.getRequestURI())
                    .log("Form without a valid CSRF token rejected");
            request.setAttribute("invalidToken", true); // Explained by the error page
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
