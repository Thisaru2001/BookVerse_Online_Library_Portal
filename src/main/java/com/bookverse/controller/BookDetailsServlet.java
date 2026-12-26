package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows one book. */
@WebServlet(name = "BookDetailsServlet", urlPatterns = "/books/details")
public class BookDetailsServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("book", services().books().getBook(id(request, "id")));
        render(request, response, "books/details");
    }
}
