package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Lists all reservations and approves or rejects them. */
@WebServlet(name = "AdminReservationServlet", urlPatterns = "/admin/reservations")
public class AdminReservationServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/reservations";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<ReservationBean> reservations = Boolean.parseBoolean(request.getParameter("pending"))
                ? services().reservations().getPendingReservations(user)
                : services().reservations().getAllReservations(user);
        request.setAttribute("reservations", reservations);
        request.setAttribute("booksById", services().books().getBooksById(
                reservations.stream().map(ReservationBean::getBookId).toList()));
        request.setAttribute("membersById", services().members().getMembersById(user,
                reservations.stream().map(ReservationBean::getMemberId).toList()));
        render(request, response, "admin/reservations");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "approve" -> {
                int reservationId = id(request, "reservationId");
                performAndRedirect(request, response, PATH, "The reservation was approved.",
                        () -> services().reservations().approve(user, reservationId));
            }
            case "reject" -> {
                int reservationId = id(request, "reservationId");
                performAndRedirect(request, response, PATH, "The reservation was rejected.",
                        () -> services().reservations().cancel(user, reservationId));
            }
            default -> throw unknownAction();
        }
    }
}
