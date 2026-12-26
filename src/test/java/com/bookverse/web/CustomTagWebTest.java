package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the custom tags on their demonstration page and on the pages of the portal. */
@ExtendWith(WebApp.class)
class CustomTagWebTest {

    private static final String DEMO = "/admin/custom-tag-demo";

    private static String section(Page page, String id) {
        return page.find("id=\"" + id + "\"[^>]*>(.*?)</(?:section|table)>");
    }

    @Test
    void onlyAdministratorsSeeTheDemo() throws Exception {
        assertEquals(302, new Browser().get(DEMO).status());
        assertEquals(403, Browser.newMember(Browser.newEmail()).get(DEMO).status());
    }

    @Test
    void demoShowsTheOutputOfTheTags() throws Exception {
        Page page = Browser.admin().get(DEMO);
        assertEquals(200, page.status(), page.body());

        String welcome = section(page, "classic-welcome");
        assertTrue(welcome.contains("Welcome back, <strong>Library Administrator</strong>. You have"));
        assertFalse(welcome.contains("This body is skipped"), welcome);
        assertTrue(section(page, "classic-status").contains(": Available</li>"));
        String collection = "Please bring your library card";
        assertTrue(page.find("id=\"page-evaluated\">(.*?)</div>").contains(collection));
        assertFalse(page.find("id=\"page-skipped\">(.*?)</div>").contains(collection));

        page.assertShows("Welcome to BookVerse Online Library Portal. We are open Monday",
                "<li>1 book</li>", "<li>The shelf is empty.</li>",
                "<p id=\"greeting\" class=\"lead\" data-area=\"admin\">Hello, Library Administrator.",
                "(direct parent: CategoryTag)", "(direct parent: IfTag)");
        assertTrue(section(page, "catalogue-tags").contains("1. The Hobbit</li>"));

        String scopes = page.find("id=\"page-context\">(.*?)</ul>");
        for (String scope : new String[] {"shelf: page", "featuredBooks: request",
                "currentUser: session", "applicationInfo: application", "unknown: none"}) {
            assertTrue(scopes.contains(scope + "</li>"), scopes);
        }

        String types = section(page, "body-content");
        assertTrue(types.contains("2 empty shelves</td>"), types);
        assertTrue(types.contains("${1 + 1} empty shelves</pre>"), types);
        assertTrue(types.contains("1. 2 empty shelves</li>"), types);
        // The page goes on after the included page that ended early
        assertTrue(page.body().strip().endsWith("</html>"));
    }

    @Test
    void portalPagesUseTheTags() throws Exception {
        Browser admin = Browser.admin();
        admin.get("/admin/dashboard").assertShows("<p class=\"lead\">Hello, Library Administrator.");
        admin.get("/home").assertShows("Welcome back, <strong>Library Administrator</strong>");
        assertFalse(new Browser().get("/home").body().contains("Welcome back"));
        new Browser().get("/login").assertShows("Welcome to BookVerse Online Library Portal.");
        new Browser().get("/books").assertShows(" books found");
    }
}
