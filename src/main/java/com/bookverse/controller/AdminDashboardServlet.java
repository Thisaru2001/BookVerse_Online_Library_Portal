package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows administrators the figures of the library. */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        request.setAttribute("books", services().books().getAllBooks());
        request.setAttribute("members", services().members().getAllMembers(user));
        request.setAttribute("pendingReservations",
                services().reservations().getPendingReservations(user));
        request.setAttribute("overdueBorrowings",
                services().borrowings().getOverdueBorrowings(user));
        render(request, response, "admin/dashboard");
    }
}
