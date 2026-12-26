package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows the public home page. */
@WebServlet(name = "HomeServlet", urlPatterns = "/home")
public class HomeServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("portalInfo", services().portalInfo().getPortalInfo());
        render(request, response, "home");
    }
}
