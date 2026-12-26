package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Shows administrators the figures of the library and what needs their attention. */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    private static final int MAX_MEMBERS = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<ReservationBean> pending = services().reservations().getPendingReservations(user);
        request.setAttribute("pendingReservations", pending);
        request.setAttribute("booksById", services().books().getBooksById(
                pending.stream().map(ReservationBean::getBookId).toList()));
        request.setAttribute("membersById", services().members().getMembersById(user,
                pending.stream().map(ReservationBean::getMemberId).toList()));
        request.setAttribute("newestMembers",
                services().members().getNewestMembers(user, MAX_MEMBERS));
        request.setAttribute("featuredBooks", services().books().getFeaturedBooks());
        request.setAttribute("statistics", services().statistics().getStatistics());
        request.setAttribute("activities",
                services().statistics().getRecentActivities(user));
        request.setAttribute("portalInfo", services().portalInfo().getPortalInfo());
        render(request, response, "admin/dashboard");
    }
}
