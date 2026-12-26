package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Academic demonstration of beans in page, request, session and application scope. */
@WebServlet(name = "AdminBeanScopeDemoServlet", urlPatterns = "/admin/bean-scope-demo")
public class AdminBeanScopeDemoServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // jsp:useBean finds this bean in the page, because name and scope are the same
        List<BookBean> featured = services().books().getFeaturedBooks();
        request.setAttribute("requestBook",
                featured.isEmpty() ? new BookBean() : featured.get(0));
        request.setAttribute("now", LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS));
        render(request, response, "admin/bean-scope-demo");
    }
}
