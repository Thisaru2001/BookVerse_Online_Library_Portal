package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Follows every link that visitors, members and administrators can reach, and checks each
 * page: no broken links or images, no unlabelled controls, no buttons without a function.
 */
@ExtendWith(WebApp.class)
class SiteCrawlerWebTest {

    private static final String CONTEXT = "/bookverse";
    private static final Set<String> FORM_TARGETS = Set.of("/login", "/register", "/logout",
            "/profile", "/reservations", "/books/search", "/admin/books", "/admin/categories",
            "/admin/members", "/admin/reservations", "/admin/borrowings", "/admin/announcements",
            "/admin/jsp-demo", "/admin/jstl-demo");

    private final Set<String> checkedResources = new HashSet<>();

    @Test
    void publicPagesAreSound() throws Exception {
        assertVisited(crawl(new Browser(), "/home"), "/home", "/login", "/register", "/books",
                "/books/search", "/books/details", "/announcements");
    }

    @Test
    void memberPagesAreSound() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        // With some data, so that lists and their buttons are checked as well
        member.post("/reservations", "action", "create", "bookId", "2");
        member.post("/reservations", "action", "create", "bookId", "3");
        String id = member.get("/reservations").find("name=\"reservationId\" value=\"(\\d+)\"");
        member.post("/reservations", "action", "cancel", "reservationId", id);

        assertVisited(crawl(member, "/dashboard"), "/home", "/books", "/books/search",
                "/books/details", "/dashboard", "/reservations", "/borrowings",
                "/reading-history", "/announcements", "/profile");
    }

    @Test
    void adminPagesAreSound() throws Exception {
        Browser admin = Browser.admin();
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        member.post("/reservations", "action", "create", "bookId", "5");
        String memberId = admin.get("/admin/borrowings")
                .find("<option value=\"(\\d+)\">Test Member \\(" + email);
        admin.post("/admin/borrowings", "action", "borrow", "dueDate", Browser.dueDate(), "memberId", memberId, "bookId", "6");

        assertVisited(crawl(admin, "/admin/dashboard"), "/admin/dashboard", "/admin/books",
                "/admin/categories", "/admin/members", "/admin/reservations",
                "/admin/borrowings", "/admin/announcements", "/books/details", "/profile",
                "/admin/jsp-demo", "/admin/el-demo", "/admin/bean-scope-demo", "/admin/jstl-demo",
                "/admin/custom-tag-demo");
    }

    private static void assertVisited(Set<String> visited, String... paths) {
        Set<String> withoutQuery = new TreeSet<>();
        visited.forEach(path -> withoutQuery.add(path.replaceFirst("\\?.*", "")));
        assertTrue(withoutQuery.containsAll(List.of(paths)), () -> "Visited only " + withoutQuery);
    }

    private Set<String> crawl(Browser browser, String start) throws Exception {
        Set<String> visited = new TreeSet<>(Set.of(start));
        Deque<String> open = new ArrayDeque<>(visited);
        while (!open.isEmpty()) {
            String path = open.remove();
            Page page = browser.get(path);
            assertEquals(200, page.status(), path);
            checkPage(browser, path, page.body());
            for (String link : all(page.body(), "<a [^>]*href=\"([^\"]*)\"")) {
                String target = link.replace("&amp;", "&").replaceFirst("(?<=.)#.*", "");
                if (target.equals("#main-content")) {
                    continue;
                }
                assertTrue(target.startsWith(CONTEXT + "/"), path + " links to " + target);
                String next = target.substring(CONTEXT.length());
                if (visited.add(next)) {
                    open.add(next);
                }
            }
        }
        return visited;
    }

    private void checkPage(Browser browser, String path, String html) throws Exception {
        // The demonstrations show source code on purpose
        String withoutCode = html.replaceAll("(?s)<(pre|code)[ >].*?</\\1>", "");
        for (String unprocessed : List.of("${", "<c:", "<t:", "<bv:", "<fmt:", "<jsp:")) {
            assertFalse(withoutCode.contains(unprocessed), path + " contains " + unprocessed);
        }
        assertEquals(1, all(html, "(<h1)[ >]").size(), path + " needs one h1");
        assertEquals(1, all(html, "(<main)[ >]").size(), path + " needs one main");

        List<String> ids = all(html, " id=\"([^\"]*)\"");
        assertEquals(new HashSet<>(ids).size(), ids.size(), path + " has duplicate ids: " + ids);
        for (String references : all(html, "aria-(?:describedby|labelledby|controls)=\"([^\"]*)\"")) {
            assertTrue(ids.containsAll(List.of(references.split(" "))), path + ": " + references);
        }

        List<String> labelled = all(html, "<label [^>]*for=\"([^\"]*)\"");
        for (String control : all(html, "(<(?:input|select|textarea) [^>]*>)")) {
            if (control.contains("type=\"hidden\"")) {
                continue;
            }
            boolean hasLabel = control.contains("type=\"checkbox\"")
                    ? html.contains("<label class=\"checkbox\">" + control)
                    : labelled.contains(all(control, " id=\"([^\"]*)\"").get(0));
            assertTrue(hasLabel, path + " has no label for " + control);
        }

        String outsideForms = html.replaceAll("(?s)<form.*?</form>", "");
        for (String button : all(outsideForms, "(<button [^>]*>)")) {
            assertTrue(button.contains("menu-toggle") || button.contains("disabled"),
                    path + " has a button without a function: " + button);
        }
        for (String text : all(html, "<button[^>]*>(.*?)</button>")) {
            assertFalse(text.replaceAll("(?s)<.*?>", "").isBlank(), path + " has an empty button");
        }
        for (String form : all(html, "(<form .*?</form>)")) {
            if (!form.contains("method=\"dialog\"")) {
                String target = all(form, "action=\"([^\"]*)\"").get(0);
                assertTrue(target.startsWith(CONTEXT)
                        && FORM_TARGETS.contains(target.substring(CONTEXT.length())),
                        path + " has a form for " + target);
                assertEquals(form.contains("method=\"post\""), form.contains("name=\"csrfToken\""),
                        path + " must have a token in post forms only: " + form);
                assertTrue(form.contains("<button"), path + " has a form without a button");
            }
        }
        checkResources(browser, path, html);
    }

    private void checkResources(Browser browser, String path, String html) throws Exception {
        List<String> resources = all(html, "<(?:link|script|img|use) [^>]*(?:href|src)=\"([^\"]*)\"");
        for (String resource : resources) {
            if (checkedResources.add(resource)) {
                String[] parts = resource.substring(CONTEXT.length()).split("#");
                Page file = browser.get(parts[0]);
                assertEquals(200, file.status(), path + " uses " + resource);
                assertTrue(parts.length == 1 || file.body().contains("id=\"" + parts[1] + "\""),
                        path + " uses the missing icon " + resource);
            }
        }
    }

    private static List<String> all(String text, String regex) {
        return Pattern.compile(regex, Pattern.DOTALL).matcher(text).results()
                .map((MatchResult match) -> match.group(1)).toList();
    }
}
