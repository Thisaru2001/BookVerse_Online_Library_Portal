package com.bookverse.controller;

import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lists loans, lends books to members and records returns. */
@WebServlet(name = "AdminBorrowingServlet", urlPatterns = "/admin/borrowings")
public class AdminBorrowingServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/borrowings";
    private static final String VIEW = "admin/borrowings";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        preparePage(request);
        render(request, response, VIEW);
    }

    private void preparePage(HttpServletRequest request) {
        MemberBean user = currentUser(request);
        List<BorrowingBean> borrowings = Boolean.parseBoolean(request.getParameter("overdue"))
                ? services().borrowings().getOverdueBorrowings(user)
                : services().borrowings().getAllBorrowings(user);
        request.setAttribute("borrowings", borrowings);
        request.setAttribute("booksById", services().books().getBooksById(
                borrowings.stream().map(BorrowingBean::getBookId).toList()));
        request.setAttribute("membersById", services().members().getMembersById(user,
                borrowings.stream().map(BorrowingBean::getMemberId).toList()));
        // Choices of the lending form
        request.setAttribute("books", services().books().getAllBooks());
        request.setAttribute("members", services().members().getAllMembers(user));
        request.setAttribute("usualDueDate", services().borrowings().usualDueDate());
        request.setAttribute("earliestDueDate", services().borrowings().earliestDueDate());
        request.setAttribute("latestDueDate", services().borrowings().latestDueDate());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "borrow" -> lend(request, response);
            case "return" -> {
                int borrowingId = id(request, "borrowingId");
                performAndRedirect(request, response, PATH, "The return was recorded.",
                        () -> services().borrowings().returnBook(user, borrowingId));
            }
            default -> throw unknownAction();
        }
    }

    private void lend(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<String, String> errors = new HashMap<>();
        for (String field : List.of("memberId", "bookId")) {
            if (text(request, field) == null) {
                errors.put(field, "is required"); // Nothing was chosen in the list
            }
        }
        LocalDate dueDate = date(request, "dueDate", errors);
        if (errors.isEmpty()) {
            MemberBean user = currentUser(request);
            int memberId = id(request, "memberId");
            int bookId = id(request, "bookId");
            try {
                performAndRedirect(request, response, PATH, "The loan was recorded.",
                        () -> services().borrowings().borrowBook(user, memberId, bookId, dueDate));
                return;
            } catch (ValidationException e) {
                errors.putAll(e.getErrors());
            }
        }
        preparePage(request);
        renderRejected(request, response, VIEW, errors);
    }

    /** Reads the date sent by a date field, such as 2026-01-31. */
    private static LocalDate date(HttpServletRequest request, String name,
                                  Map<String, String> errors) {
        String value = text(request, name);
        if (value == null) {
            errors.put(name, "is required");
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            errors.put(name, "must be a valid date");
            return null;
        }
    }
}
