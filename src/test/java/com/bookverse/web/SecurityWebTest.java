package com.bookverse.web;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Attacks the running application. Login and access by role are in AuthenticationWebTest. */
@ExtendWith(WebApp.class)
class SecurityWebTest {

    private static final String SCRIPT = "<script>alert(\"x\")</script>";

    // ----- Cross-site request forgery

    @Test
    void formsWithoutTheTokenOfTheSessionChangeNothing() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        String[] reserve = {"action", "create", "bookId", "7"};
        String foreignToken = Browser.newMember(Browser.newEmail()).token();

        Page missing = member.postWithoutToken("/reservations", reserve);
        assertEquals(403, missing.status());
        assertTrue(missing.body().contains("could not be verified"), missing.body());
        for (String wrong : List.of("", "wrong", foreignToken)) {
            assertEquals(403, member.postWithoutToken("/reservations", "action", "create",
                    "bookId", "7", "csrfToken", wrong).status());
        }
        assertFalse(member.get("/reservations").body().contains("reservationId"));

        member.post("/reservations", reserve).assertRedirectsTo("/reservations");
        String id = member.get("/reservations").find("name=\"reservationId\" value=\"(\\d+)\"");
        member.post("/reservations", "action", "cancel", "reservationId", id);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/login", "/register", "/logout", "/profile"})
    void everyFormNeedsAToken(String path) throws Exception {
        assertEquals(403, Browser.newMember(Browser.newEmail()).postWithoutToken(path).status());
    }

    @Test
    void loginChangesTheToken() throws Exception {
        Browser browser = new Browser();
        String before = browser.token();
        browser.logIn("nimal@bookverse.test", Browser.PASSWORD);
        assertNotEquals(before, browser.token());
    }

    // ----- Sessions

    @Test
    void sessionExpires() throws Exception {
        assertEquals(30, WebApp.sessionTimeoutMinutes());
        Browser member = Browser.newMember(Browser.newEmail());
        assertEquals(200, member.get("/dashboard").status());

        WebApp.letSessionExpire(member.sessionCookie().getValue());

        member.get("/dashboard").assertRedirectsTo("/login?next=%2Fdashboard");
        member.get("/login").assertShows("Your session has expired. Please log in again.");

        // A form that was open all the time
        Browser other = Browser.newMember(Browser.newEmail());
        String token = other.token();
        WebApp.letSessionExpire(other.sessionCookie().getValue());
        other.postWithoutToken("/logout", "csrfToken", token).assertRedirectsTo("/login");
        other.get("/login").assertShows("Your session has expired. Please try again.");
    }

    @Test
    void changingThePasswordMakesAStolenSessionIdUseless() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        String stolen = member.sessionCookie().getValue();
        member.post("/profile", "action", "password", "currentPassword", Browser.PASSWORD,
                "password", "brand new one", "confirmPassword", "brand new one")
                .assertRedirectsTo("/profile");
        assertEquals(200, member.get("/profile").status());

        member.useSessionId(stolen);
        assertEquals(302, member.get("/profile").status());
    }

    // ----- Injection

    @ParameterizedTest
    @ValueSource(strings = {"' OR '1'='1", "admin@bookverse.test' --", "'; DROP TABLE members; --"})
    void sqlInTheLoginIsOnlyText(String attack) throws Exception {
        assertEquals(400, new Browser().logIn(attack, attack).status());
        assertEquals(400, new Browser().logIn("admin@bookverse.test", attack).status());
        Browser.admin(); // The table still exists
    }

    @ParameterizedTest
    @ValueSource(strings = {"' OR '1'='1", "%' OR 1=1 --", "'; DROP TABLE books; --",
            "' UNION SELECT password_hash FROM members --"})
    void sqlInTheSearchIsOnlyText(String attack) throws Exception {
        String value = Browser.encode(attack);
        new Browser().get("/books/search?q=" + value).assertShows("0 books found");
        new Browser().get("/books/search?category=" + value).assertShows("0 books found");
        new Browser().get("/books").assertShows("Atomic Habits");
    }

    @Test
    void userContentIsEscapedEverywhere() throws Exception {
        String escaped = "&lt;script&gt;alert(&#034;x&#034;)&lt;/script&gt;";
        Browser admin = Browser.admin();
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        member.post("/profile", "action", "update", "fullName", SCRIPT, "address", SCRIPT)
                .assertRedirectsTo("/profile");
        admin.post("/admin/books", "action", "create", "isbn", "9780000000903", "title", SCRIPT,
                "author", SCRIPT, "publisher", SCRIPT, "description", SCRIPT, "category", "Science",
                "publicationYear", "2020", "totalCopies", "1").assertRedirectsTo("/admin/books");
        String book = admin.get("/admin/books?q=9780000000903")
                .find("name=\"id\" value=\"(\\d+)\"");
        admin.post("/admin/announcements", "action", "create", "title", SCRIPT, "content", SCRIPT,
                "category", "GENERAL", "active", "true").assertRedirectsTo("/admin/announcements");
        member.post("/reservations", "action", "create", "bookId", book);

        for (String path : List.of("/home", "/dashboard", "/profile", "/reservations",
                "/announcements", "/books/details?id=" + book,
                "/books/search?q=" + Browser.encode(SCRIPT))) {
            assertEscaped(member.get(path), escaped, path);
        }
        for (String path : List.of("/admin/dashboard", "/admin/members", "/admin/reservations",
                "/admin/borrowings", "/admin/announcements", "/admin/books?q=9780000000903",
                "/admin/books?action=edit&id=" + book)) {
            assertEscaped(admin.get(path), escaped, path);
        }
        Page login = new Browser().post("/login", "email", SCRIPT, "next", SCRIPT);
        assertFalse(login.body().contains(SCRIPT));
        assertFalse(new Browser().get("/" + Browser.encode(SCRIPT)).body().contains(SCRIPT));

        String reservation = member.get("/reservations")
                .find("name=\"reservationId\" value=\"(\\d+)\"");
        member.post("/reservations", "action", "cancel", "reservationId", reservation);
        admin.post("/admin/books", "action", "delete", "id", book);
        String announcement = admin.get("/admin/announcements")
                .find(java.util.regex.Pattern.quote(escaped) + ".*?name=\"id\" value=\"(\\d+)\"");
        admin.post("/admin/announcements", "action", "delete", "id", announcement);
    }

    private static void assertEscaped(Page page, String escaped, String path) {
        assertEquals(200, page.status(), path);
        assertFalse(page.body().contains(SCRIPT), path);
        assertTrue(page.body().contains(escaped), () -> path + ": " + page.body());
    }

    // ----- Records of other members

    @Test
    void membersCannotUseTheIdsOfOthers() throws Exception {
        Browser owner = Browser.newMember(Browser.newEmail());
        owner.post("/reservations", "action", "create", "bookId", "9");
        String id = owner.get("/reservations").find("name=\"reservationId\" value=\"(\\d+)\"");

        Browser other = Browser.newMember(Browser.newEmail());
        assertEquals(403, other.post("/reservations", "action", "cancel",
                "reservationId", id).status());
        // The member is taken from the session, whatever the request says
        assertFalse(other.get("/reservations?memberId=1&reservationId=" + id).body()
                .contains("value=\"" + id + "\""));
        assertEquals(403, other.post("/admin/reservations", "action", "approve",
                "reservationId", id).status());

        owner.post("/reservations", "action", "cancel", "reservationId", id)
                .assertRedirectsTo("/reservations"); // It was still active
        owner.get("/reservations").assertShows("The reservation was cancelled.");
    }

    // ----- Validation of loans

    @Test
    void loanFormIsValidated() throws Exception {
        Browser admin = Browser.admin();
        String email = Browser.newEmail();
        Browser.newMember(email);
        String member = admin.get("/admin/borrowings")
                .find("<option value=\"(\\d+)\">Test Member \\(" + email);

        Page empty = admin.post("/admin/borrowings", "action", "borrow");
        assertEquals(400, empty.status());
        for (String message : List.of("Member is required", "Book is required",
                "Due date is required")) {
            assertTrue(empty.body().contains(message), message);
        }
        for (String date : List.of("tomorrow", "2026-02-30", LocalDate.now().toString(),
                LocalDate.now().plusDays(61).toString())) {
            Page invalid = admin.post("/admin/borrowings", "action", "borrow",
                    "memberId", member, "bookId", "10", "dueDate", date);
            assertEquals(400, invalid.status(), date);
            assertTrue(invalid.body().contains("Due date must be"), date);
            assertTrue(invalid.body().contains("value=\"" + member + "\" selected"), date);
        }
        for (String memberId : List.of("999999", "1")) { // Unknown, and an administrator
            admin.post("/admin/borrowings", "action", "borrow", "memberId", memberId,
                    "bookId", "10", "dueDate", Browser.dueDate())
                    .assertRedirectsTo("/admin/borrowings");
            admin.get("/admin/borrowings").assertShows("Books are lent only to members");
        }
        assertEquals(404, admin.post("/admin/borrowings", "action", "borrow", "memberId", member,
                "bookId", "999999", "dueDate", Browser.dueDate()).status());
    }

    // ----- Headers

    @Test
    void responsesCarrySecurityHeaders() throws Exception {
        for (String path : List.of("/home", "/no-such-page", "/WEB-INF/web.xml",
                "/assets/js/main.js", "/admin/books")) {
            Page page = new Browser().get(path);
            assertTrue(page.header("Content-Security-Policy").contains("default-src 'self'"), path);
            assertEquals("nosniff", page.header("X-Content-Type-Options"), path);
            assertEquals("DENY", page.header("X-Frame-Options"), path);
            assertEquals("same-origin", page.header("Referrer-Policy"), path);
            assertNull(page.header("Strict-Transport-Security"), path);
        }
        assertEquals("no-store", new Browser().get("/home").header("Cache-Control"));
        assertNull(new Browser().get("/assets/css/main.css").header("Cache-Control"));
        // The policy would block these
        String home = new Browser().get("/home").body();
        assertFalse(home.contains("<script>") || home.contains(" style=") || home.contains("<style"));
    }

    @Test
    void cookiesAreSecureWhereHttpsIsConfigured() throws Exception {
        assertFalse(sessionCookieOf(WebApp.baseUrl()).contains("Secure"));

        System.setProperty("bookverse.security.https", "true");
        WebApp.Server server;
        try {
            server = new WebApp.Server("jdbc:h2:mem:https-tests", "https-tests");
        } finally {
            System.clearProperty("bookverse.security.https");
        }
        try {
            assertTrue(sessionCookieOf(server.url()).contains("; Secure"));
            assertNotNull(request(server.url()).headers()
                    .firstValue("Strict-Transport-Security").orElse(null));
        } finally {
            server.close();
        }
    }

    private static String sessionCookieOf(String baseUrl) throws Exception {
        return request(baseUrl).headers().firstValue("Set-Cookie").orElseThrow();
    }

    private static HttpResponse<String> request(String baseUrl) throws Exception {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/home")).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    // ----- Errors and logging

    @Test
    void errorPagesExplainWithoutDetails() throws Exception {
        Page badRequest = new Browser().get("/books/details?id=x");
        assertEquals(400, badRequest.status());
        assertTrue(badRequest.body().contains("<h1>Bad request</h1>"));
        assertEquals(404, new Browser().get("/no-such-page").status());

        Page failure = new Browser().get("/test-failure");
        assertEquals(500, failure.status());
        assertTrue(failure.body().contains("Something went wrong"));
        for (String detail : List.of("jdbc", "top-secret", "Exception", "com.bookverse",
                "Apache Tomcat")) {
            assertFalse(failure.body().contains(detail), detail);
        }
    }

    @Test
    void logHelpsWithDebuggingButContainsNoSecrets() throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger("com.bookverse");
        ListAppender<ILoggingEvent> entries = new ListAppender<>() {
            @Override
            protected void append(ILoggingEvent entry) {
                entry.prepareForDeferredProcessing(); // Copies the request id of this thread
                super.append(entry);
            }
        };
        entries.list = new CopyOnWriteArrayList<>(); // The server logs in its own threads
        entries.start();
        logger.addAppender(entries);
        Page failure;
        try {
            new Browser().logIn("someone@example.com", "my-secret-password");
            new Browser().get("/books/search?q=private-search");
            failure = new Browser().get("/test-failure");
        } finally {
            logger.detachAppender(entries);
        }

        String reference = failure.find("Reference for the library: <code>(\\w+)</code>");
        ILoggingEvent error = entries.list.stream()
                .filter(entry -> entry.getMessage().equals("Request failed")).findFirst().orElseThrow();
        assertEquals(reference, error.getMDCPropertyMap().get("requestId"));
        assertEquals(WebApp.FAILURE, error.getThrowableProxy().getMessage());

        String log = entries.list.stream().map(entry -> entry.getFormattedMessage() + " "
                + entry.getKeyValuePairs()).toList().toString();
        assertTrue(log.contains("Login failed") && log.contains("/bookverse/books/search"), log);
        for (String secret : List.of("my-secret-password", "someone@example.com", "private-search")) {
            assertFalse(log.contains(secret), secret);
        }
    }
}
