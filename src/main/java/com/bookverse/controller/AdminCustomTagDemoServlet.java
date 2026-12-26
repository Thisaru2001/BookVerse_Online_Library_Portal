package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Academic demonstration of the tag files and of the tag handlers written in Java. */
@WebServlet(name = "AdminCustomTagDemoServlet", urlPatterns = "/admin/custom-tag-demo")
public class AdminCustomTagDemoServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("featuredBooks", services().books().getFeaturedBooks());
        request.setAttribute("allBooks", services().books().getAllBooks());
        request.setAttribute("categories", services().categories().getAllCategories());
        render(request, response, "admin/custom-tag-demo");
    }
}
