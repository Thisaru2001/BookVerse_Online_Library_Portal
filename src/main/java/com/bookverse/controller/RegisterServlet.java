package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** Shows the registration form and creates member accounts. */
@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "register";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("member", new MemberBean());
        render(request, response, VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean member = new MemberBean();
        member.setFullName(text(request, "fullName"));
        member.setEmail(text(request, "email"));
        member.setPhone(text(request, "phone"));
        member.setAddress(text(request, "address"));
        request.setAttribute("member", member);

        String password = request.getParameter("password");
        if (password != null && !password.equals(request.getParameter("confirmPassword"))) {
            renderRejected(request, response, VIEW,
                    Map.of("confirmPassword", "does not match the password"));
            return;
        }
        try {
            services().members().register(member, password);
        } catch (ValidationException e) {
            renderRejected(request, response, VIEW, e.getErrors());
            return;
        } catch (BusinessRuleException e) {
            renderRejected(request, response, VIEW, Map.of("email", e.getMessage()));
            return;
        }
        redirectWithMessage(request, response, "/login", "Your account was created. Please log in.");
    }
}
