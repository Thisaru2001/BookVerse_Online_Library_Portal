package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(WebApp.class)
class AuthenticationWebTest {

    @Test
    void registrationThenLoginThenLogout() throws Exception {
        Browser browser = new Browser();
        String email = Browser.newEmail();
        browser.get("/register").assertShows("Create account");
        browser.post("/register", "fullName", "Zoë <b>Silva</b>", "email", email,
                "password", "long enough", "confirmPassword", "long enough")
                .assertRedirectsTo("/login");
        browser.get("/login").assertShows("Your account was created");
        assertFalse(browser.get("/login").body().contains("Your account was created"));

        browser.logIn(email, "long enough").assertRedirectsTo("/dashboard");
        browser.get("/dashboard").assertShows("Welcome, Zoë &lt;b&gt;Silva&lt;/b&gt;", "Log out");
        browser.get("/login").assertRedirectsTo("/dashboard");

        browser.post("/logout").assertRedirectsTo("/home");
        browser.get("/home").assertShows("You have been logged out", "Log in");
        browser.get("/dashboard").assertRedirectsTo("/login?next=%2Fdashboard");
    }

    @Test
    void rejectedRegistrationKeepsTheInputButNotThePassword() throws Exception {
        Browser browser = new Browser();

        Page invalid = browser.post("/register", "fullName", "Kamal", "email", "nonsense",
                "password", "secret7", "confirmPassword", "secret7");
        assertEquals(400, invalid.status());
        assertTrue(invalid.body().contains("must be a valid email address"));
        assertTrue(invalid.body().contains("must have at least 8 characters"));
        assertTrue(invalid.body().contains("value=\"Kamal\""));
        assertFalse(invalid.body().contains("secret7"));

        Page mismatch = browser.post("/register", "fullName", "Kamal", "email",
                Browser.newEmail(), "password", "long enough", "confirmPassword", "different");
        assertEquals(400, mismatch.status());
        assertTrue(mismatch.body().contains("does not match the password"));

        Page empty = browser.post("/register");
        assertEquals(400, empty.status());
        assertTrue(empty.body().contains("is required"));
    }

    @Test
    void registrationRejectsExistingEmailAndIgnoresRole() throws Exception {
        String email = Browser.newEmail();
        Browser browser = new Browser();
        browser.post("/register", "fullName", "Eve", "email", email, "role", "ADMIN",
                "password", "long enough", "confirmPassword", "long enough")
                .assertRedirectsTo("/login");
        browser.logIn(email, "long enough").assertRedirectsTo("/dashboard");
        assertEquals(403, browser.get("/admin/dashboard").status());

        Page duplicate = new Browser().post("/register", "fullName", "Eve", "email", email,
                "password", "long enough", "confirmPassword", "long enough");
        assertEquals(400, duplicate.status());
        assertTrue(duplicate.body().contains("already registered"));
    }

    @Test
    void failedLoginDoesNotRevealTheReason() throws Exception {
        Page wrongPassword = new Browser().logIn("admin@bookverse.test", "wrong");
        Page unknownEmail = new Browser().logIn("nobody@example.com", "wrong");

        for (Page page : new Page[] {wrongPassword, unknownEmail, new Browser().post("/login")}) {
            assertEquals(400, page.status());
            assertTrue(page.body().contains("Email or password is not correct"));
        }
    }

    @Test
    void loginReplacesTheSessionAndCookieIsProtected() throws Exception {
        Browser browser = new Browser();
        browser.get("/login");
        String before = browser.sessionCookie().getValue();

        browser.logIn("nimal@bookverse.test", Browser.PASSWORD);

        assertNotEquals(before, browser.sessionCookie().getValue());
        assertTrue(browser.sessionCookie().isHttpOnly());
    }

    @Test
    void logoutEndsTheSessionOnTheServer() throws Exception {
        Browser browser = new Browser();
        browser.logIn("nimal@bookverse.test", Browser.PASSWORD);
        String stolen = browser.sessionCookie().getValue();
        assertEquals(405, browser.get("/logout").status());
        assertEquals(200, browser.get("/dashboard").status());

        browser.post("/logout");
        browser.useSessionId(stolen);

        assertEquals(302, browser.get("/dashboard").status());
    }

    @Test
    void loginContinuesToTheRequestedPage() throws Exception {
        Browser browser = new Browser();
        browser.get("/admin/books?action=edit&id=1")
                .assertRedirectsTo("/login?next=%2Fadmin%2Fbooks%3Faction%3Dedit%26id%3D1");
        browser.get("/login?next=%2Fadmin%2Fbooks%3Faction%3Dedit%26id%3D1")
                .assertShows("value=\"/admin/books?action=edit&amp;id=1\"");

        browser.post("/login", "email", "admin@bookverse.test", "password", "Admin@123",
                "next", "/admin/books?action=edit&id=1")
                .assertRedirectsTo("/admin/books?action=edit&id=1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://evil.example/", "//evil.example/", "/\\evil.example/"})
    void loginNeverRedirectsToAnotherSite(String target) throws Exception {
        new Browser().post("/login", "email", "nimal@bookverse.test",
                "password", Browser.PASSWORD, "next", target).assertRedirectsTo("/dashboard");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/dashboard", "/reservations", "/borrowings", "/reading-history"})
    void memberRoutesAdmitOnlyMembers(String path) throws Exception {
        new Browser().get(path).assertRedirectsTo("/login?next=" + Browser.encode(path));
        assertEquals(403, Browser.admin().get(path).status());

        Page page = Browser.newMember(Browser.newEmail()).get(path);
        assertEquals(200, page.status());
        assertEquals("no-store", page.header("Cache-Control"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin/dashboard", "/admin/books", "/admin/books?action=new",
            "/admin/categories", "/admin/members", "/admin/reservations", "/admin/borrowings",
            "/admin/announcements", "/admin/announcements?action=new"})
    void adminRoutesAdmitOnlyAdministrators(String path) throws Exception {
        new Browser().get(path).assertRedirectsTo("/login?next=" + Browser.encode(path));
        Page denied = Browser.newMember(Browser.newEmail()).get(path);
        assertEquals(403, denied.status());
        assertTrue(denied.body().contains("Access denied"));
        assertEquals(200, Browser.admin().get(path).status());
    }

    @Test
    void formSubmissionsAreProtectedToo() throws Exception {
        String[] deletion = {"action", "delete", "id", "1"};
        new Browser().post("/admin/books", deletion).assertRedirectsTo("/login");
        assertEquals(403, Browser.newMember(Browser.newEmail())
                .post("/admin/books", deletion).status());
        assertEquals(403, Browser.admin()
                .post("/reservations", "action", "create", "bookId", "1").status());
        assertEquals(200, new Browser().get("/books/details?id=1").status());
    }
}
