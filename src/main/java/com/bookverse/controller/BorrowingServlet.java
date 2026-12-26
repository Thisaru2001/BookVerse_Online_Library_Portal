package com.bookverse.controller;

import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Shows the books the logged-in member has at the moment, with due dates and fines. */
@WebServlet(name = "BorrowingServlet", urlPatterns = "/borrowings")
public class BorrowingServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<BorrowingBean> borrowings =
                services().borrowings().getCurrentBorrowings(user, user.getId());
        request.setAttribute("borrowings", borrowings);
        request.setAttribute("booksById", services().books().getBooksById(
                borrowings.stream().map(BorrowingBean::getBookId).toList()));
        render(request, response, "my-borrowings");
    }
}
