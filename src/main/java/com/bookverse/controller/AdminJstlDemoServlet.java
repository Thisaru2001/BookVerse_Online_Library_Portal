package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Academic demonstration of the JSTL Core tags with books, members and reservations. The
 * POST action {@code redirect} shows a page that consists of c:redirect only.
 */
@WebServlet(name = "AdminJstlDemoServlet", urlPatterns = "/admin/jstl-demo")
public class AdminJstlDemoServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    private static final int MAX_MEMBERS = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<ReservationBean> reservations = services().reservations().getAllReservations(user);
        request.setAttribute("books", services().books()
                .searchPage(text(request, "q"), null, false, 1).getBooks());
        request.setAttribute("members", services().members().getNewestMembers(user, MAX_MEMBERS));
        request.setAttribute("reservations", reservations);
        request.setAttribute("booksById", services().books().getBooksById(
                reservations.stream().map(ReservationBean::getBookId).toList()));
        render(request, response, "admin/jstl-demo");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!action(request).equals("redirect")) {
            throw unknownAction();
        }
        render(request, response, "admin/demo/jstl-redirect");
    }
}
