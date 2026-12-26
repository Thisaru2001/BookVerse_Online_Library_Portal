package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.ValidationException;
import com.bookverse.util.UserSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** Shows and changes the account of the logged-in user, including the password. */
@WebServlet(name = "ProfileServlet", urlPatterns = "/profile")
public class ProfileServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/profile";
    private static final String VIEW = "profile";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("member", currentUser(request));
        render(request, response, VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (action(request)) {
            case "update" -> update(request, response);
            case "password" -> changePassword(request, response);
            default -> throw unknownAction();
        }
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        // The form can change name, phone and address; the rest comes from the session
        MemberBean changes = new MemberBean();
        changes.setId(user.getId());
        changes.setEmail(user.getEmail());
        changes.setRole(user.getRole());
        changes.setCreatedAt(user.getCreatedAt());
        changes.setFullName(text(request, "fullName"));
        changes.setPhone(text(request, "phone"));
        changes.setAddress(text(request, "address"));
        try {
            UserSession.refresh(request, services().members().updateProfile(user, changes));
        } catch (ValidationException e) {
            request.setAttribute("member", changes);
            renderRejected(request, response, VIEW, e.getErrors());
            return;
        }
        redirectWithMessage(request, response, PATH, "Your profile was saved.");
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        request.setAttribute("member", user);
        String password = request.getParameter("password");
        if (password != null && !password.equals(request.getParameter("confirmPassword"))) {
            renderRejected(request, response, VIEW,
                    Map.of("confirmPassword", "does not match the new password"));
            return;
        }
        try {
            services().members().changePassword(user,
                    request.getParameter("currentPassword"), password);
        } catch (ValidationException e) {
            renderRejected(request, response, VIEW, e.getErrors());
            return;
        }
        // If somebody had stolen the session id, it is now useless
        request.changeSessionId();
        redirectWithMessage(request, response, PATH, "Your password was changed.");
    }
}
