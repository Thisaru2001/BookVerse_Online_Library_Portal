package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.util.SafeRedirect;
import com.bookverse.util.UserSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/** Shows the login form and starts the session of a user. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);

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
            // Without the email: users sometimes type their password into the wrong field
            LOG.atWarn().addKeyValue("address", request.getRemoteAddr()).log("Login failed");
            renderRejected(request, response, "login",
                    Map.of("login", "Email or password is not correct"));
            return;
        }
        UserSession.logIn(request, user.get());
        LOG.atInfo().addKeyValue("userId", user.get().getId()).log("Login succeeded");
        // "next" comes from the browser, so it is only followed within this application
        redirect(request, response, SafeRedirect.localPathOr(
                request.getParameter("next"), UserSession.homePathOf(user.get())));
    }
}
