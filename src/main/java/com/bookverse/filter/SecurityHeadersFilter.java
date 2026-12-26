package com.bookverse.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Adds response headers that switch on protection in the browser. */
public class SecurityHeadersFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    /**
     * Only files of this site may run or style a page, so injected scripts do nothing. Cover
     * images may come from any HTTPS address.
     */
    private static final String CONTENT_SECURITY_POLICY = "default-src 'self'; "
            + "img-src 'self' https:; object-src 'none'; base-uri 'none'; "
            + "form-action 'self'; frame-ancestors 'none'";

    private static final int ONE_YEAR_SECONDS = 365 * 24 * 60 * 60;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        response.setHeader("Content-Security-Policy", CONTENT_SECURITY_POLICY);
        // No guessing of content types, which could turn a text into a script
        response.setHeader("X-Content-Type-Options", "nosniff");
        // For old browsers that do not know frame-ancestors: no clickjacking in a hidden frame
        response.setHeader("X-Frame-Options", "DENY");
        // Other sites do not learn which page a visitor came from
        response.setHeader("Referrer-Policy", "same-origin");
        response.setHeader("Permissions-Policy", "camera=(), geolocation=(), microphone=()");
        if (!request.getServletPath().startsWith("/assets/")) {
            // Pages show the user and must not reappear with the Back button after logging out
            response.setHeader("Cache-Control", "no-store");
        }
        // Only where HTTPS is guaranteed: browsers would refuse plain HTTP for a year
        if (getServletContext().getSessionCookieConfig().isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=" + ONE_YEAR_SECONDS);
        }
        chain.doFilter(request, response);
    }
}
