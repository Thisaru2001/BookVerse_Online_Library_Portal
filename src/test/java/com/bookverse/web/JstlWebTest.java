package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the output of the JSTL Core tags on the demonstration page and in the portal. */
@ExtendWith(WebApp.class)
class JstlWebTest {

    private static final String DEMO = "/admin/jstl-demo";

    private Browser admin;

    @BeforeEach
    void logIn() throws Exception {
        admin = Browser.admin();
    }

    private static String byId(Page page, String id) {
        return page.find("id=\"" + id + "\">\\s*(.*?)\\s*</(?:p|span|strong|code)>");
    }

    private static String list(Page page, String id) {
        return page.find("id=\"" + id + "\">(.*?)</ul>");
    }

    /** Adds a book and returns its id. */
    private String addBook(String isbn, String title, int copies) throws Exception {
        admin.post("/admin/books", "action", "create", "isbn", isbn, "title", title,
                "author", "Author", "category", "Science", "publicationYear", "2001",
                "totalCopies", String.valueOf(copies)).assertRedirectsTo("/admin/books");
        return admin.get("/admin/books?q=" + isbn).find("action=edit&amp;id=(\\d+)");
    }

    private void deleteBook(String id) throws Exception {
        admin.post("/admin/books", "action", "delete", "id", id)
                .assertRedirectsTo("/admin/books");
    }

    // ----- Demonstration page

    @Test
    void onlyAdministratorsSeeTheDemo() throws Exception {
        assertEquals(302, new Browser().get(DEMO).status());
        Browser member = Browser.newMember(Browser.newEmail());
        assertEquals(403, member.get(DEMO).status());
        assertEquals(403, member.post(DEMO, "action", "redirect").status());
        assertEquals(400, admin.post(DEMO, "action", "other").status());
    }

    @Test
    void setRemoveAndOutWork() throws Exception {
        Page page = admin.get(DEMO);
        assertEquals("A3", byId(page, "set-value"));
        assertEquals("removed", byId(page, "removed-value"));
        assertEquals("New title", byId(page, "set-property"));
        assertEquals("&lt;b&gt;Great&lt;/b&gt; &amp; useful", byId(page, "out-escaped"));
        assertEquals("No nickname", byId(page, "out-default"));

        Page typed = admin.get(DEMO + "?q=" + Browser.encode("<script>x</script>")
                + "&copies=" + Browser.encode("<script>y</script>"));
        assertEquals("&lt;script&gt;x&lt;/script&gt;", byId(typed, "out-escaped"));
        assertFalse(typed.body().contains("<script>x") || typed.body().contains("<script>y"));
    }

    @Test
    void catchTurnsAnExceptionIntoAMessage() throws Exception {
        assertTrue(byId(admin.get(DEMO), "catch-result").contains("is not a number. Caught: Jsp"));
        assertEquals("Order 12 copies.", byId(admin.get(DEMO + "?copies=12"), "catch-result"));
    }

    @Test
    void urlContainsContextPathAndEncodedParameters() throws Exception {
        assertEquals("/bookverse/books/search?q=C%23+%26+Java&amp;available=true",
                byId(admin.get(DEMO), "built-url"));
    }

    @Test
    void importAndRedirectWork() throws Exception {
        Page page = admin.get(DEMO);
        assertTrue(byId(page, "imported").startsWith("You can keep a book for 14 days."));
        assertFalse(page.body().contains("id=\"redirected\""));

        admin.post(DEMO, "action", "redirect").assertRedirectsTo(DEMO + "?redirected=true");
        admin.get(DEMO + "?redirected=true").assertShows("The browser came here through c:redirect.");
    }

    @Test
    void choosesTheTextForEachStateOfABook() throws Exception {
        String available = addBook("9780000000101", "Jstlbook one", 1);
        String lent = addBook("9780000000118", "Jstlbook two", 1);
        String none = addBook("9780000000125", "Jstlbook zero", 0);
        Browser member = Browser.newMember(Browser.newEmail());
        member.post("/reservations", "action", "create", "bookId", lent);
        String reservation = member.get("/reservations")
                .find("name=\"reservationId\" value=\"(\\d+)\"");
        admin.post("/admin/reservations", "action", "approve", "reservationId", reservation);

        String demo = list(admin.get(DEMO + "?q=Jstlbook"), "book-list");
        assertTrue(Pattern.compile("1\\. Jstlbook one.*>Available<.*2\\. Jstlbook two"
                + ".*>All lent or held<.*3\\. Jstlbook zero.*>No copies<", Pattern.DOTALL)
                .matcher(demo).find(), demo);
        new Browser().get("/books/search?q=Jstlbook").assertShows("Jstlbook one",
                "Available: 1 of 1", "Not available: 0 of 1", "No copies in the library");

        member.post("/reservations", "action", "cancel", "reservationId", reservation);
        deleteBook(available);
        deleteBook(lent);
        deleteBook(none);
    }

    @Test
    void emptyCollectionsShowAMessage() throws Exception {
        Page demo = admin.get(DEMO + "?q=nosuchbook");
        assertEquals("No book contains this word.", byId(demo, "no-books"));
        assertFalse(list(demo, "book-list").contains("<li>"));
        assertFalse(admin.get(DEMO).body().contains("id=\"no-books\""));

        Page catalogue = new Browser().get("/books/search?q=nosuchbook");
        catalogue.assertShows("No book matches your search");
        assertFalse(catalogue.body().contains("book-grid"));
        Browser.newMember(Browser.newEmail()).get("/dashboard").assertShows(
                "You have no books on loan", "You have no active reservations");
    }

    @Test
    void demoListsMembersWithConditionalBadges() throws Exception {
        String email = Browser.newEmail();
        Browser.newMember(email);
        String id = admin.get("/admin/members")
                .find(email + "</td>.*?name=\"memberId\" value=\"(\\d+)\"");
        assertFalse(list(admin.get(DEMO), "member-list").contains("Deactivated"));

        admin.post("/admin/members", "action", "deactivate", "memberId", id);
        try {
            assertTrue(list(admin.get(DEMO), "member-list").contains("Deactivated"));
            assertTrue(list(admin.get("/admin/dashboard"), "newest-members")
                    .contains("Deactivated"));
        } finally {
            admin.post("/admin/members", "action", "activate", "memberId", id);
        }
    }

    // ----- Portal pages

    @Test
    void memberDashboardShowsOwnReservationsAndOverdueWarning() throws Exception {
        String bookId = addBook("9780000000132", "Dashboard <Book>", 2);
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        Browser other = Browser.newMember(Browser.newEmail());
        assertFalse(member.get("/dashboard").body().contains("id=\"overdue-warning\""));

        member.post("/reservations", "action", "create", "bookId", bookId);
        String waiting = list(member.get("/dashboard"), "reservation-status");
        assertTrue(waiting.contains("Dashboard &lt;Book&gt;"), waiting);
        assertTrue(waiting.contains("Pending") && waiting.contains("Waiting for the library"));
        assertFalse(other.get("/dashboard").body().contains("Dashboard &lt;Book&gt;"));

        // The administrator approves with the button of the dashboard
        String pending = list(admin.get("/admin/dashboard"), "pending-reservations");
        assertTrue(pending.contains("Dashboard &lt;Book&gt;"), pending);
        String reservationId = Browser.find(pending, "Dashboard &lt;Book&gt;.*?name=\"reservationId\" value=\"(\\d+)\"");
        admin.post("/admin/reservations", "action", "approve", "reservationId", reservationId)
                .assertRedirectsTo("/admin/reservations");
        assertTrue(list(member.get("/dashboard"), "reservation-status").contains("Collect by"));

        String memberId = admin.get("/admin/borrowings")
                .find("<option value=\"(\\d+)\">Test Member \\(" + email);
        admin.post("/admin/borrowings", "action", "borrow", "dueDate", Browser.dueDate(), "memberId", memberId,
                "bookId", bookId);
        WebApp.updateDatabase("UPDATE borrowings SET borrow_date = DATEADD(DAY, -10, CURRENT_DATE),"
                + " due_date = DATEADD(DAY, -3, CURRENT_DATE) WHERE book_id = ?",
                Integer.valueOf(bookId));
        member.get("/dashboard").assertShows("id=\"overdue-warning\"", "One book is overdue.");
        assertFalse(other.get("/dashboard").body().contains("id=\"overdue-warning\""));

        String loanId = admin.get("/admin/borrowings")
                .find("Dashboard &lt;Book&gt;</td>.*?name=\"borrowingId\" value=\"(\\d+)\"");
        admin.post("/admin/borrowings", "action", "return", "borrowingId", loanId);
        assertFalse(member.get("/dashboard").body().contains("id=\"overdue-warning\""));
        deleteBook(bookId);
    }

    @Test
    void dashboardOffersApprovalOnlyWhileACopyIsAvailable() throws Exception {
        String bookId = addBook("9780000000149", "Single copy", 1);
        Browser first = Browser.newMember(Browser.newEmail());
        Browser second = Browser.newMember(Browser.newEmail());
        first.post("/reservations", "action", "create", "bookId", bookId);
        second.post("/reservations", "action", "create", "bookId", bookId);
        String firstId = first.get("/reservations")
                .find("name=\"reservationId\" value=\"(\\d+)\"");
        String secondId = second.get("/reservations")
                .find("name=\"reservationId\" value=\"(\\d+)\"");

        admin.post("/admin/reservations", "action", "approve", "reservationId", firstId);
        String pending = list(admin.get("/admin/dashboard"), "pending-reservations");
        assertTrue(pending.contains("No copy available"), pending);
        assertFalse(pending.contains("value=\"" + secondId + "\""), pending);

        first.post("/reservations", "action", "cancel", "reservationId", firstId);
        second.post("/reservations", "action", "cancel", "reservationId", secondId);
        deleteBook(bookId);
    }

    @Test
    void sharedRulesAreImportedForEachTopic() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        member.post("/reservations", "action", "create", "bookId", "8");
        member.get("/reservations").assertShows("An approved reservation is held for 3 days.");
        String id = member.get("/reservations").find("name=\"reservationId\" value=\"(\\d+)\"");
        member.post("/reservations", "action", "cancel", "reservationId", id);
    }
}
