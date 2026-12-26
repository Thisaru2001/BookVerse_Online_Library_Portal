package com.bookverse.controller;

import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Lists loans, lends books to members and records returns. */
@WebServlet(name = "AdminBorrowingServlet", urlPatterns = "/admin/borrowings")
public class AdminBorrowingServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/borrowings";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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
        render(request, response, "admin/borrowings");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "borrow" -> {
                int memberId = id(request, "memberId");
                int bookId = id(request, "bookId");
                performAndRedirect(request, response, PATH, "The loan was recorded.",
                        () -> services().borrowings().borrowBook(user, memberId, bookId));
            }
            case "return" -> {
                int borrowingId = id(request, "borrowingId");
                performAndRedirect(request, response, PATH, "The return was recorded.",
                        () -> services().borrowings().returnBook(user, borrowingId));
            }
            default -> throw unknownAction();
        }
    }
}
