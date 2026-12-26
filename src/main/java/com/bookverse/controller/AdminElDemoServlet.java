package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Academic demonstration of the EL operators, applied to books of the catalogue. */
@WebServlet(name = "AdminElDemoServlet", urlPatterns = "/admin/el-demo")
public class AdminElDemoServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<BookBean> books = services().books().searchPage(null, null, false, 1).getBooks();
        request.setAttribute("books", books);
        // An empty catalogue still gives a page, with the default values of a new bean
        request.setAttribute("book", books.isEmpty() ? new BookBean() : books.get(0));
        request.setAttribute("categories", services().categories().getAllCategories());
        request.setAttribute("bookCounts", services().categories().getBookCounts());
        render(request, response, "admin/el-demo");
    }
}
