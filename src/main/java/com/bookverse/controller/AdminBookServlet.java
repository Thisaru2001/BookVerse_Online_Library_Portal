package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Lists, adds, changes and deletes books. */
@WebServlet(name = "AdminBookServlet", urlPatterns = "/admin/books")
public class AdminBookServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/books";
    private static final String FORM = "admin/book-form";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "" -> {
                request.setAttribute("bookPage", services().books().searchPage(
                        request.getParameter("q"), null, false, page(request)));
                render(request, response, "admin/books");
            }
            case "new" -> {
                prepareForm(request, new BookBean());
                render(request, response, FORM);
            }
            case "edit" -> {
                prepareForm(request, services().books().getBook(id(request, "id")));
                render(request, response, FORM);
            }
            default -> throw unknownAction();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "create" -> save(request, response, 0);
            case "update" -> save(request, response, id(request, "id"));
            case "delete" -> {
                int bookId = id(request, "id");
                performAndRedirect(request, response, PATH, "The book was deleted.",
                        () -> services().books().deleteBook(user, bookId));
            }
            default -> throw unknownAction();
        }
    }

    /** Adds the submitted book if the id is 0, otherwise changes the book with this id. */
    private void save(HttpServletRequest request, HttpServletResponse response, int id)
            throws ServletException, IOException {
        Map<String, String> errors = new HashMap<>();
        BookBean book = new BookBean();
        book.setId(id);
        book.setIsbn(text(request, "isbn"));
        book.setTitle(text(request, "title"));
        book.setAuthor(text(request, "author"));
        book.setPublisher(text(request, "publisher"));
        book.setDescription(text(request, "description"));
        book.setCategory(text(request, "category"));
        book.setCoverImage(text(request, "coverImage"));
        book.setPublicationYear(number(request, "publicationYear", errors));
        book.setTotalCopies(number(request, "totalCopies", errors));

        if (errors.isEmpty()) {
            try {
                if (id == 0) {
                    services().books().addBook(currentUser(request), book);
                } else {
                    services().books().updateBook(currentUser(request), book);
                }
                redirectWithMessage(request, response, PATH, "The book was saved.");
                return;
            } catch (ValidationException e) {
                errors.putAll(e.getErrors());
            } catch (BusinessRuleException e) {
                errors.put("isbn", e.getMessage());
            }
        }
        prepareForm(request, book);
        renderRejected(request, response, FORM, errors);
    }

    private void prepareForm(HttpServletRequest request, BookBean book) {
        request.setAttribute("book", book);
        request.setAttribute("categories", services().categories().getAllCategories());
    }
}
