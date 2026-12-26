package com.bookverse.controller;

import com.bookverse.service.PortalInfoService;
import com.bookverse.service.ServiceRegistry;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Controller of the home page: asks the service for the model, then forwards to the view. */
@WebServlet(name = "HomeServlet", urlPatterns = "/home")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/home.jsp";

    private transient PortalInfoService portalInfoService;

    @Override
    public void init() {
        ServiceRegistry services = (ServiceRegistry)
                getServletContext().getAttribute(ServiceRegistry.class.getName());
        portalInfoService = services.portalInfo();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("portalInfo", portalInfoService.getPortalInfo());
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
