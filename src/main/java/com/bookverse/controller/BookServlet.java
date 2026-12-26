package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Lists the whole catalogue. */
@WebServlet(name = "BookServlet", urlPatterns = "/books")
public class BookServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("books", services().books().getAllBooks());
        request.setAttribute("categories", services().categories().getAllCategories());
        render(request, response, "books/list");
    }
}
