package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows administrators the figures and recent activities of the library. */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("statistics", services().statistics().getStatistics());
        request.setAttribute("activities",
                services().statistics().getRecentActivities(currentUser(request)));
        request.setAttribute("portalInfo", services().portalInfo().getPortalInfo());
        render(request, response, "admin/dashboard");
    }
}
