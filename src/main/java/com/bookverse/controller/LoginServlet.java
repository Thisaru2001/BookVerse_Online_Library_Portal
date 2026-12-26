package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.util.SafeRedirect;
import com.bookverse.util.UserSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/** Shows the login form and starts the session of a user. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends BaseController {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        if (user != null) {
            redirect(request, response, UserSession.homePathOf(user));
        } else {
            render(request, response, "login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Optional<MemberBean> user = services().authentication()
                .authenticate(text(request, "email"), request.getParameter("password"));
        if (user.isEmpty()) {
            renderRejected(request, response, "login",
                    Map.of("login", "Email or password is not correct"));
            return;
        }
        UserSession.logIn(request, user.get());
        // "next" comes from the browser, so it is only followed within this application
        redirect(request, response, SafeRedirect.localPathOr(
                request.getParameter("next"), UserSession.homePathOf(user.get())));
    }
}
