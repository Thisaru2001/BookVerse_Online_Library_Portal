package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import com.bookverse.model.BorrowingStatus;
import com.bookverse.util.RecentlyViewed;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

/** Shows members their loans, reservations, reading activity and the latest announcements. */
@WebServlet(name = "DashboardServlet", urlPatterns = "/dashboard")
public class DashboardServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        List<BorrowingBean> borrowings =
                services().borrowings().getCurrentBorrowings(user, user.getId());
        List<BorrowingBean> history =
                services().borrowings().getReadingHistory(user, user.getId());
        List<ReservationBean> reservations =
                services().reservations().getActiveReservations(user, user.getId());
        List<Integer> viewedIds = RecentlyViewed.bookIds(request);
        Map<Integer, BookBean> booksById = services().books().getBooksById(Stream.of(
                        borrowings.stream().map(BorrowingBean::getBookId),
                        history.stream().map(BorrowingBean::getBookId),
                        reservations.stream().map(ReservationBean::getBookId),
                        viewedIds.stream())
                .flatMap(Function.identity()).toList());

        request.setAttribute("borrowings", borrowings);
        request.setAttribute("overdueCount", borrowings.stream()
                .filter(loan -> BorrowingStatus.OVERDUE.name().equals(loan.getStatus())).count());
        request.setAttribute("history", history);
        request.setAttribute("reservations", reservations);
        request.setAttribute("booksById", booksById);
        // A viewed book may have been deleted since
        request.setAttribute("recentlyViewed", viewedIds.stream()
                .map(booksById::get).filter(Objects::nonNull).toList());
        request.setAttribute("announcements",
                services().announcements().getActiveAnnouncements());
        render(request, response, "dashboard");
    }
}
