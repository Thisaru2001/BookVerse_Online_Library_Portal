package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the results of the academic demonstration pages, not only that they load. */
@ExtendWith(WebApp.class)
class JspDemoWebTest {

    private static final String[] PAGES =
            {"/admin/jsp-demo", "/admin/el-demo", "/admin/bean-scope-demo"};

    private Browser admin;

    @BeforeEach
    void logIn() throws Exception {
        admin = Browser.admin();
    }

    /** Returns the text in the Result column next to an expression. */
    private static String result(Page page, String expression) {
        String code = expression.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("'", "&#039;");
        return page.find("<code>" + Pattern.quote(code) + "</code></td>\\s*<td[^>]*>(.*?)</td>")
                .strip();
    }

    private static void assertResults(Page page, Map<String, String> expected) {
        assertEquals(200, page.status());
        expected.forEach((expression, value) ->
                assertEquals(value, result(page, expression), expression));
    }

    private static String byId(Page page, String id) {
        return page.find("id=\"" + id + "\">\\s*(.*?)\\s*</");
    }

    /** Waits first: the page shows milliseconds, and two requests may fall into the same one. */
    private static Page scopeDemoLater(Browser browser) throws Exception {
        Thread.sleep(20);
        return browser.get("/admin/bean-scope-demo");
    }

    @Test
    void onlyAdministratorsSeeTheDemos() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        for (String path : PAGES) {
            assertEquals(403, member.get(path).status(), path);
            assertEquals(302, new Browser().get(path).status(), path);
        }
        assertEquals(400, admin.get("/admin/jsp-demo?example=other").status());
        assertEquals(400, admin.post("/admin/jsp-demo", "action", "other").status());
    }

    @Test
    void showsAllElevenImplicitObjects() throws Exception {
        Page first = admin.get("/admin/jsp-demo");
        assertResults(first, Map.of(
                "${requestScope.searchMessage}", "No search yet",
                "${param.q}", "(no search word)",
                "${fn:join(paramValues.categories, ', ')}", "(none chosen)",
                "${fn:join(headerValues['Accept-Language'], ' | ')}", "(not sent)",
                "${cookie.jspDemoLastVisit.value}", "(first visit)"));

        Page page = admin.get("/admin/jsp-demo?q=the&categories=Fantasy&categories=Fiction",
                "User-Agent", "Demo <Browser>",
                "Accept-Language", "si", "Accept-Language", "en");
        assertResults(page, Map.ofEntries(
                Map.entry("${pageScope.pageHeading}", "Implicit objects"),
                Map.entry("${sessionScope.currentUser.fullName}", "Library Administrator"),
                Map.entry("${applicationScope.applicationInfo.name}",
                        "BookVerse Online Library Portal"),
                Map.entry("${param.q}", "the"),
                Map.entry("${fn:join(paramValues.categories, ', ')}", "Fantasy, Fiction"),
                Map.entry("${header['User-Agent']}", "Demo &lt;Browser&gt;"),
                Map.entry("${fn:join(headerValues['Accept-Language'], ' | ')}", "si | en"),
                Map.entry("${initParam['library.openingHours']}", "Monday to Friday, 9:00 to 17:00"),
                Map.entry("${pageContext.request.method}", "GET"),
                Map.entry("${pageContext.request.contextPath}", "/bookverse")));
        assertTrue(result(page, "${requestScope.searchMessage}").matches("Books found: [1-9]\\d*"));
        assertTrue(result(page, "${cookie.jspDemoLastVisit.value}")
                .matches("\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d(:\\d\\d)?"));
    }

    @Test
    void beansAreCreatedFilledAndRead() throws Exception {
        Page page = admin.get("/admin/jsp-demo");
        assertEquals("Untitled suggestion", byId(page, "suggestion-title"));
        assertEquals("2", byId(page, "suggestion-copies"));
        assertEquals("Library Administrator", byId(page, "reader-name"));
        assertEquals("MEMBER", byId(page, "reader-role"));
        // The value was given with jsp:attribute
        assertEquals("Suggested by Library Administrator", byId(page, "suggestion-description"));

        // jsp:setProperty with param, and escaping of what the user typed
        Page typed = admin.get("/admin/jsp-demo?q=" + Browser.encode("<script>x</script>"));
        assertEquals("&lt;script&gt;x&lt;/script&gt;", byId(typed, "suggestion-title"));
        assertFalse(typed.body().contains("<script>x"));
    }

    @Test
    void includesAPageWithParameters() throws Exception {
        String list = admin.get("/admin/jsp-demo").find("id=\"included-books\">(.*?)</ul>");
        for (int position = 1; position <= 4; position++) {
            assertTrue(Pattern.compile("<li><span>" + position + "\\. \\w").matcher(list).find(), list);
        }
    }

    @Test
    void forwardKeepsTheRequestAndRedirectStartsANewOne() throws Exception {
        assertResults(admin.get("/admin/jsp-demo?example=forward"), Map.of(
                "${param.sentBy}", "forward-source.jsp",
                "${requestScope.servletNote}", "Set by the servlet in request scope",
                "${requestScope.forwardedBook.title}", "Book prepared by forward-source.jsp",
                "${pageScope.pageNote}", "(empty)",
                "${requestScope.flash.text}", "(empty)"));

        admin.post("/admin/jsp-demo", "action", "redirect")
                .assertRedirectsTo("/admin/jsp-demo?example=result");
        Page redirected = admin.get("/admin/jsp-demo?example=result");
        assertResults(redirected, Map.of(
                "${param.sentBy}", "(empty)",
                "${requestScope.servletNote}", "(empty)",
                "${requestScope.forwardedBook.title}", "(empty)",
                "${pageScope.pageNote}", "(empty)"));
        assertTrue(result(redirected, "${requestScope.flash.text}").contains("survived"));
    }

    @Test
    void evaluatesTheOperators() throws Exception {
        // A book with known values that is first in the alphabetical catalogue
        admin.post("/admin/books", "action", "create", "isbn", "9780000000002",
                "title", "!Demo", "author", "Ann <Author>", "category", "Science",
                "publicationYear", "1999", "totalCopies", "3").assertRedirectsTo("/admin/books");
        Page page = admin.get("/admin/el-demo");
        String id = admin.get("/admin/books?q=9780000000002")
                .find("action=edit&amp;id=(\\d+)");
        admin.post("/admin/books", "action", "delete", "id", id)
                .assertRedirectsTo("/admin/books");

        assertResults(page, Map.of(
                "${book.title}", "!Demo",
                "${book['title']}", "!Demo",
                "${book[property]}", "Ann &lt;Author&gt;",
                "${initParam['library.openingHours']}", "Monday to Friday, 9:00 to 17:00"));
        assertResults(page, Map.of(
                "${book.totalCopies + 1}", "4",
                "${book.totalCopies - book.availableCopies}", "0",
                "${applicationInfo.dailyFine * 3}", "30.00",
                "${book.totalCopies / 2}", "1.5",
                "${book.totalCopies % 2}", "1",
                "${(1 + 2) * 3}", "9"));
        assertResults(page, Map.of(
                "${book.availableCopies == book.totalCopies}", "true",
                "${book.category != 'History'}", "true",
                "${book.publicationYear < 2000}", "true",
                "${book.totalCopies > 100}", "false",
                "${book.availableCopies <= book.totalCopies}", "true",
                "${book.totalCopies ge 1}", "true"));
        assertResults(page, Map.of(
                "${book.available && book.totalCopies > 1}", "true",
                "${empty book.isbn || book.available}", "true",
                "${not book.available}", "false",
                "${empty book.coverImage}", "true",
                "${not empty books}", "true",
                "${book.available ? 'Can be borrowed' : 'Please wait'}", "Can be borrowed"));
        assertResults(page, Map.of(
                "${books[0].title}", "!Demo",
                "${books.size()}", "12",
                "${book.title += ' by ' += book.author}", "!Demo by Ann &lt;Author&gt;",
                "${fn:toUpperCase(book.category)}", "SCIENCE",
                "${fn:length(book.title)}", "5"));
        assertTrue(result(page, "${bookCounts[categories[0].id]}").matches("\\d+"));
        assertTrue(result(page, "${books.stream().filter(b -> b.available).count()}")
                .matches("[1-9]|1[0-2]"));
    }

    @Test
    void beansLiveAsLongAsTheirScope() throws Exception {
        Page first = admin.get("/admin/bean-scope-demo");
        Page reloaded = scopeDemoLater(admin);

        assertNotEquals(byId(first, "page-time"), byId(reloaded, "page-time"));
        assertNotEquals(byId(first, "request-time"), byId(reloaded, "request-time"));
        assertEquals(byId(first, "session-time"), byId(reloaded, "session-time"));
        assertEquals(byId(first, "application-time"), byId(reloaded, "application-time"));

        admin.post("/logout");
        admin.logIn("admin@bookverse.test", "Admin@123");
        Page newSession = scopeDemoLater(admin);
        assertNotEquals(byId(first, "session-time"), byId(newSession, "session-time"));
        assertEquals(byId(first, "application-time"), byId(newSession, "application-time"));
    }

    @Test
    void usersDoNotSeeEachOthersSessionBeans() throws Exception {
        String email = Browser.newEmail();
        Browser other = Browser.newMember(email);
        WebApp.updateDatabase("UPDATE members SET role = 'ADMIN' WHERE email = ?", email);
        try {
            Page mine = admin.get("/admin/bean-scope-demo");
            Page theirs = scopeDemoLater(other);
            // Asked again, to notice if the second user had replaced the first one's bean
            Page mineAgain = admin.get("/admin/bean-scope-demo");

            assertTrue(mine.body().contains("Library Administrator"));
            assertFalse(mineAgain.body().contains("Test Member"));
            assertTrue(theirs.body().contains("Test Member"));
            assertFalse(theirs.body().contains("Library Administrator"));
            assertNotEquals(byId(mine, "session-time"), byId(theirs, "session-time"));
            assertEquals(byId(mine, "session-time"), byId(mineAgain, "session-time"));
            assertEquals(byId(mine, "application-time"), byId(theirs, "application-time"));
        } finally {
            WebApp.updateDatabase("UPDATE members SET role = 'MEMBER' WHERE email = ?", email);
        }
    }

    @Test
    void onlyTheIncludeDirectiveSharesThePageScope() throws Exception {
        Page page = admin.get("/admin/bean-scope-demo");
        String directive = page.find("id=\"static-include\">(.*?)</ul>");
        String action = page.find("id=\"dynamic-include\">(.*?)</ul>");

        assertTrue(directive.contains("Page scope: visible"), directive);
        assertTrue(action.contains("Page scope: not visible"), action);
        for (String scope : new String[] {"Request", "Session", "Application"}) {
            assertTrue(directive.contains(scope + " scope: visible"), directive);
            assertTrue(action.contains(scope + " scope: visible"), action);
        }
    }

    @Test
    void sensitiveValuesAreNotShown() throws Exception {
        for (String path : PAGES) {
            String body = admin.get(path).body();
            for (String secret : new String[] {admin.sessionCookie().getValue(), "JSESSIONID",
                    "admin@bookverse.test", "$2a$", "$2b$", "passwordHash"}) {
                assertFalse(body.contains(secret), path + " shows " + secret);
            }
        }
    }
}
