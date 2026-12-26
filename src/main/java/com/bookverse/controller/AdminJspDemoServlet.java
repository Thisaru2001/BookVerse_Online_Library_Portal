package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Academic demonstration of the EL implicit objects and the JSP standard actions.
 * {@code example=forward} and the POST action {@code redirect} lead to the same page, once
 * within the request and once with a new one.
 */
@WebServlet(name = "AdminJspDemoServlet", urlPatterns = "/admin/jsp-demo")
public class AdminJspDemoServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    private static final String LAST_VISIT_COOKIE = "jspDemoLastVisit";
    private static final int COOKIE_DAYS = 30;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String example = text(request, "example");
        if (example == null) {
            showDemo(request, response);
        } else if (example.equals("forward")) {
            noteForNextPage(request);
            render(request, response, "admin/demo/forward-source");
        } else if (example.equals("result")) {
            render(request, response, "admin/demo/forward-target");
        } else {
            throw unknownAction();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!action(request).equals("redirect")) {
            throw unknownAction();
        }
        noteForNextPage(request); // Lost on purpose: the redirect starts a new request
        redirectWithMessage(request, response, "/admin/jsp-demo?example=result",
                "This message survived the redirect, because it was kept in the session.");
    }

    private void showDemo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<BookBean> featured = services().books().getFeaturedBooks();
        request.setAttribute("featuredBooks", featured);
        request.setAttribute("categories", services().categories().getAllCategories());
        request.setAttribute("searchMessage", searchMessage(request));
        rememberVisit(request, response);
        render(request, response, "admin/jsp-demo");
    }

    /** Searches in the chosen categories, or in all if none is chosen. */
    private String searchMessage(HttpServletRequest request) {
        String keyword = text(request, "q");
        String[] chosen = request.getParameterValues("categories");
        if (keyword == null && chosen == null) {
            return "No search yet";
        }
        int found = 0;
        for (String category : chosen == null ? new String[] {null} : chosen) {
            found += services().books().searchPage(keyword, category, false, 1).getTotalBooks();
        }
        return "Books found: " + found;
    }

    /** The page shows the cookie of the previous visit; the new value arrives with the next. */
    private void rememberVisit(HttpServletRequest request, HttpServletResponse response) {
        Cookie cookie = new Cookie(LAST_VISIT_COOKIE,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        cookie.setPath(request.getContextPath() + "/admin/jsp-demo");
        cookie.setMaxAge(COOKIE_DAYS * 24 * 60 * 60);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure()
                || getServletContext().getSessionCookieConfig().isSecure());
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
    }

    private static void noteForNextPage(HttpServletRequest request) {
        request.setAttribute("servletNote", "Set by the servlet in request scope");
    }
}
