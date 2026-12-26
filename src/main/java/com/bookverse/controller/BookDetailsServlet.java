package com.bookverse.controller;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.model.UserRole;
import com.bookverse.util.RecentlyViewed;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Shows one book and whether the logged-in member has reserved it. */
@WebServlet(name = "BookDetailsServlet", urlPatterns = "/books/details")
public class BookDetailsServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        BookBean book = services().books().getBook(id(request, "id"));
        request.setAttribute("book", book);
        MemberBean user = currentUser(request);
        if (user != null && UserRole.MEMBER.name().equals(user.getRole())) {
            RecentlyViewed.add(request, book.getId());
            services().reservations().findActiveReservation(user, book.getId())
                    .ifPresent(found -> request.setAttribute("reservation", found));
        }
        render(request, response, "book-details");
    }
}
