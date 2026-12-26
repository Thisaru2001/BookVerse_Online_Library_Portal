package com.bookverse.controller;

import com.bookverse.beans.MemberBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Lists the accounts and blocks or unblocks them. */
@WebServlet(name = "AdminMemberServlet", urlPatterns = "/admin/members")
public class AdminMemberServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/members";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("members",
                services().members().getAllMembers(currentUser(request)));
        render(request, response, "admin/members");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        boolean active = switch (action(request)) {
            case "activate" -> true;
            case "deactivate" -> false;
            default -> throw unknownAction();
        };
        int memberId = id(request, "memberId");
        performAndRedirect(request, response, PATH, "The account was updated.",
                () -> services().members().setActive(user, memberId, active));
    }
}
