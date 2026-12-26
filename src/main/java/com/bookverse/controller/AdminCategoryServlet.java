package com.bookverse.controller;

import com.bookverse.beans.CategoryBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** Lists, adds, changes and deletes book categories. */
@WebServlet(name = "AdminCategoryServlet", urlPatterns = "/admin/categories")
public class AdminCategoryServlet extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/categories";
    private static final String VIEW = "admin/categories";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CategoryBean category = switch (action(request)) {
            case "" -> new CategoryBean();
            case "edit" -> services().categories().getCategory(id(request, "id"));
            default -> throw unknownAction();
        };
        preparePage(request, category);
        render(request, response, VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MemberBean user = currentUser(request);
        switch (action(request)) {
            case "create" -> save(request, response, 0);
            case "update" -> save(request, response, id(request, "id"));
            case "delete" -> {
                int categoryId = id(request, "id");
                performAndRedirect(request, response, PATH, "The category was deleted.",
                        () -> services().categories().deleteCategory(user, categoryId));
            }
            default -> throw unknownAction();
        }
    }

    /** Adds the submitted category if the id is 0, otherwise changes the one with this id. */
    private void save(HttpServletRequest request, HttpServletResponse response, int id)
            throws ServletException, IOException {
        CategoryBean category = new CategoryBean();
        category.setId(id);
        category.setName(text(request, "name"));
        category.setDescription(text(request, "description"));

        Map<String, String> errors;
        try {
            if (id == 0) {
                services().categories().addCategory(currentUser(request), category);
            } else {
                services().categories().updateCategory(currentUser(request), category);
            }
            redirectWithMessage(request, response, PATH, "The category was saved.");
            return;
        } catch (ValidationException e) {
            errors = e.getErrors();
        } catch (BusinessRuleException e) {
            errors = Map.of("name", e.getMessage());
        }
        preparePage(request, category);
        renderRejected(request, response, VIEW, errors);
    }

    private void preparePage(HttpServletRequest request, CategoryBean category) {
        request.setAttribute("category", category);
        request.setAttribute("categories", services().categories().getAllCategories());
        request.setAttribute("bookCounts", services().categories().getBookCounts());
    }
}
