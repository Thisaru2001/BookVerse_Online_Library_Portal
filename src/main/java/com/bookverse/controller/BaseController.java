package com.bookverse.controller;

import com.bookverse.beans.FlashMessage;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.exception.BadRequestException;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.service.ServiceRegistry;
import com.bookverse.util.UserSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

/**
 * Common work of all controllers: finding the services, reading parameters, rendering views,
 * redirecting, and translating exceptions of the lower layers to HTTP errors.
 */
abstract class BaseController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FLASH = "flash";

    private transient ServiceRegistry services;

    @Override
    public void init() {
        services = (ServiceRegistry)
                getServletContext().getAttribute(ServiceRegistry.class.getName());
    }

    protected final ServiceRegistry services() {
        return services;
    }

    /** Calls doGet, doPost and so on; the error pages of web.xml display the resulting status. */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            super.service(request, response);
        } catch (BadRequestException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (AccessDeniedException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Returns the logged-in user, or null on public pages. */
    protected static MemberBean currentUser(HttpServletRequest request) {
        return UserSession.currentUser(request);
    }

    // ----- Responses

    /** Forwards to a view below WEB-INF, which browsers cannot request directly. */
    protected static void render(HttpServletRequest request, HttpServletResponse response,
                                 String view) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(FLASH) != null) {
            request.setAttribute(FLASH, session.getAttribute(FLASH));
            session.removeAttribute(FLASH);
        }
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    /** Shows a form again with messages by field name; the status tells that it was rejected. */
    protected static void renderRejected(HttpServletRequest request, HttpServletResponse response,
                                         String view, Map<String, String> errors)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("errors", errors);
        render(request, response, view);
    }

    /** Redirects to a path of this application. */
    protected static void redirect(HttpServletRequest request, HttpServletResponse response,
                                   String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /** Redirects after a successful form submission (Post/Redirect/Get). */
    protected static void redirectWithMessage(HttpServletRequest request,
                                              HttpServletResponse response,
                                              String path, String message) throws IOException {
        flash(request, message, false);
        redirect(request, response, path);
    }

    /**
     * Runs an operation that was started by a button, then redirects. A violated library rule
     * is reported to the user on the next page.
     */
    protected static void performAndRedirect(HttpServletRequest request,
                                             HttpServletResponse response, String path,
                                             String message, Runnable operation)
            throws IOException {
        try {
            operation.run();
            flash(request, message, false);
        } catch (BusinessRuleException e) {
            flash(request, e.getMessage(), true);
        }
        redirect(request, response, path);
    }

    private static void flash(HttpServletRequest request, String message, boolean error) {
        request.getSession().setAttribute(FLASH, new FlashMessage(message, error));
    }

    // ----- Parameters

    /** Returns a parameter without surrounding spaces, or null if it is missing or blank. */
    protected static String text(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null || value.isBlank() ? null : value.strip();
    }

    /** Returns the parameter that selects an operation, or an empty string. */
    protected static String action(HttpServletRequest request) {
        String action = request.getParameter("action");
        return action == null ? "" : action;
    }

    /** Returns the id of a record; anything but a positive number is a bad request. */
    protected static int id(HttpServletRequest request, String name) {
        try {
            int id = Integer.parseInt(request.getParameter(name));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // Also thrown for a missing parameter; reported below
        }
        throw new BadRequestException("Parameter " + name + " must be a positive number");
    }

    /** Reads a number that a user typed; a mistake is recorded as an error of the field. */
    protected static int number(HttpServletRequest request, String name,
                                Map<String, String> errors) {
        try {
            return Integer.parseInt(text(request, name));
        } catch (NumberFormatException e) {
            errors.put(name, "must be a whole number");
            return 0;
        }
    }

    /** Returns the requested page of a list; anything but a number means the first page. */
    protected static int page(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    protected static BadRequestException unknownAction() {
        return new BadRequestException("Unknown action");
    }
}
