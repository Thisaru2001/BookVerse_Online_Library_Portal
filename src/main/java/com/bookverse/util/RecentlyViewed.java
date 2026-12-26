package com.bookverse.util;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

/** The books a user has looked at during the current session, latest first. */
public final class RecentlyViewed {

    private static final String ATTRIBUTE = "recentlyViewed";
    private static final int MAX_BOOKS = 4;

    private RecentlyViewed() {
    }

    public static void add(HttpServletRequest request, int bookId) {
        // A new list each time, because parallel requests share the session
        ArrayList<Integer> ids = new ArrayList<>(bookIds(request));
        ids.remove(Integer.valueOf(bookId));
        ids.add(0, bookId);
        if (ids.size() > MAX_BOOKS) {
            ids.remove(MAX_BOOKS);
        }
        request.getSession().setAttribute(ATTRIBUTE, ids);
    }

    @SuppressWarnings("unchecked")
    public static List<Integer> bookIds(HttpServletRequest request) {
        Object ids = request.getSession().getAttribute(ATTRIBUTE);
        return ids == null ? List.of() : (List<Integer>) ids;
    }
}
