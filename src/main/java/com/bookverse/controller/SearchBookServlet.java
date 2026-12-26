package com.bookverse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Searches the catalogue by title, author, ISBN and category. Uses GET, so that results can be bookmarked. */
@WebServlet(name = "SearchBookServlet", urlPatterns = "/books/search")
public class SearchBookServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean availableOnly = Boolean.parseBoolean(request.getParameter("available"));
        request.setAttribute("bookPage", services().books().searchPage(request.getParameter("q"),
                request.getParameter("category"), availableOnly, page(request)));
        request.setAttribute("categories", services().categories().getAllCategories());
        render(request, response, "books");
    }
}
