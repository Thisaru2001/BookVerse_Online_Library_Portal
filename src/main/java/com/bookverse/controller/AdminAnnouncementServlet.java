package com.bookverse.controller;

import com.bookverse.beans.AnnouncementBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Lists, writes, publishes and deletes announcements. */
@WebServlet(name = "AdminAnnouncementServlet", urlPatterns = "/admin/announcements")
public class AdminAnnouncementServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/announcements";
    private static final String FORM = "admin/announcement-form";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "" -> {
                request.setAttribute("announcements",
                        services().announcements().getAllAnnouncements(user));
                render(request, response, "admin/announcements");
            }
            case "new" -> {
                request.setAttribute("announcement", new AnnouncementBean());
                render(request, response, FORM);
            }
            case "edit" -> {
                request.setAttribute("announcement",
                        services().announcements().getAnnouncement(user, id(request, "id")));
                render(request, response, FORM);
            }
            default -> throw unknownAction();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "create" -> save(request, response, 0);
            case "update" -> save(request, response, id(request, "id"));
            case "delete" -> {
                int announcementId = id(request, "id");
                performAndRedirect(request, response, PATH, "The announcement was deleted.",
                        () -> services().announcements().deleteAnnouncement(user, announcementId));
            }
            default -> throw unknownAction();
        }
    }

    /** Adds the submitted announcement if the id is 0, otherwise changes the one with this id. */
    private void save(HttpServletRequest request, HttpServletResponse response, int id)
            throws ServletException, IOException {
        AnnouncementBean announcement = new AnnouncementBean();
        announcement.setId(id);
        announcement.setTitle(text(request, "title"));
        announcement.setContent(text(request, "content"));
        announcement.setCategory(text(request, "category"));
        // An unchecked checkbox sends no parameter
        announcement.setActive(Boolean.parseBoolean(request.getParameter("active")));
        try {
            if (id == 0) {
                services().announcements().addAnnouncement(currentUser(request), announcement);
            } else {
                services().announcements().updateAnnouncement(currentUser(request), announcement);
            }
        } catch (ValidationException e) {
            request.setAttribute("announcement", announcement);
            renderRejected(request, response, FORM, e.getErrors());
            return;
        }
        redirectWithMessage(request, response, PATH, "The announcement was saved.");
    }
}
