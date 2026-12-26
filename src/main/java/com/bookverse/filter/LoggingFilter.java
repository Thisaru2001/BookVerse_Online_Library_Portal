package com.bookverse.filter;

import com.bookverse.beans.MemberBean;
import com.bookverse.util.UserSession;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

/**
 * Logs the outcome of each request as key-value pairs, and unexpected errors with their stack
 * trace. All log entries of a request carry the same id, which the error page shows too.
 *
 * <p>Parameters are left out on purpose: they contain passwords and personal data.
 */
public class LoggingFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LoggingFilter.class);

    private static final String REQUEST_ID = "requestId";
    private static final int ID_LENGTH = 8;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        String requestId = UUID.randomUUID().toString().substring(0, ID_LENGTH);
        long start = System.nanoTime();
        MDC.put(REQUEST_ID, requestId);
        request.setAttribute(REQUEST_ID, requestId);
        try {
            chain.doFilter(request, response);
            LOG.atDebug()
                    .addKeyValue("method", request.getMethod())
                    .addKeyValue("path", request.getRequestURI())
                    .addKeyValue("status", response.getStatus())
                    .addKeyValue("userId", userId(request))
                    .addKeyValue("millis", (System.nanoTime() - start) / 1_000_000)
                    .log("Request handled");
        } catch (ServletException | RuntimeException e) {
            LOG.atError()
                    .addKeyValue("method", request.getMethod())
                    .addKeyValue("path", request.getRequestURI())
                    .setCause(e)
                    .log("Request failed");
            throw e; // The server answers with status 500 and the error page
        } finally {
            MDC.remove(REQUEST_ID); // The server uses the thread for other requests
        }
    }

    private static Object userId(HttpServletRequest request) {
        MemberBean user = UserSession.currentUser(request);
        return user == null ? "-" : user.getId();
    }
}
