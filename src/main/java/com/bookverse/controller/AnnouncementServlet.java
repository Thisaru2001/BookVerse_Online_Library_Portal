package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows the published announcements to everyone. */
@WebServlet(name = "AnnouncementServlet", urlPatterns = "/announcements")
public class AnnouncementServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("announcements",
                services().announcements().getActiveAnnouncements());
        render(request, response, "announcements");
    }
}
