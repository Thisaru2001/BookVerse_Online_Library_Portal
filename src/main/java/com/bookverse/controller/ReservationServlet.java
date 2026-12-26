package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Shows, creates and cancels the reservations of the logged-in member. */
@WebServlet(name = "ReservationServlet", urlPatterns = "/reservations")
public class ReservationServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/reservations";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<ReservationBean> reservations =
                services().reservations().getReservationsByMember(user, user.getId());
        request.setAttribute("reservations", reservations);
        request.setAttribute("booksById", services().books().getBooksById(
                reservations.stream().map(ReservationBean::getBookId).toList()));
        render(request, response, "my-reservations");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "create" -> {
                int bookId = id(request, "bookId");
                performAndRedirect(request, response, PATH, "The book was reserved.",
                        () -> services().reservations().reserve(user, bookId));
            }
            case "cancel" -> {
                int reservationId = id(request, "reservationId");
                performAndRedirect(request, response, PATH, "The reservation was cancelled.",
                        () -> services().reservations().cancel(user, reservationId));
            }
            default -> throw unknownAction();
        }
    }
}
