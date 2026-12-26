package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The seven workflows of the final acceptance test, from the page to the database. Each test
 * follows one workflow from beginning to end; special cases are in the other test classes.
 */
@ExtendWith(WebApp.class)
class WorkflowWebTest {

    private static final String MEMBER_ID = "SELECT id FROM members WHERE email = ?";

    private Browser admin;

    @BeforeEach
    void logIn() throws Exception {
        admin = Browser.admin();
    }

    /** Adds a book through the form and returns its id. */
    private String addBook(String title, int copies) throws Exception {
        String isbn = String.valueOf(
                ThreadLocalRandom.current().nextLong(1_000_000_000_000L, 10_000_000_000_000L));
        admin.post("/admin/books", "action", "create", "isbn", isbn, "title", title,
                "author", "Workflow Author", "category", "Science", "publicationYear", "2020",
                "totalCopies", String.valueOf(copies)).assertRedirectsTo("/admin/books");
        return WebApp.queryDatabase("SELECT id FROM books WHERE isbn = ?", isbn);
    }

    private static String availableCopies(String bookId) throws Exception {
        return WebApp.queryDatabase("SELECT available_copies FROM books WHERE id = ?", bookId);
    }

    @Test
    void workflow1Registration() throws Exception {
        String email = Browser.newEmail();
        Browser visitor = new Browser();
        visitor.get("/register").assertShows("Create your account");
        String[] form = {"fullName", "Workflow Member", "email", email, "phone", "0771234567",
                "password", Browser.PASSWORD, "confirmPassword", Browser.PASSWORD};
        visitor.post("/register", form).assertRedirectsTo("/login");

        assertEquals("MEMBER",
                WebApp.queryDatabase("SELECT role FROM members WHERE email = ?", email));
        String hash = WebApp.queryDatabase(
                "SELECT password_hash FROM members WHERE email = ?", email);
        assertTrue(hash.matches("\\$2a\\$\\d\\d\\$.{53}"), hash); // The format of BCrypt
        assertFalse(hash.contains(Browser.PASSWORD));

        Page duplicate = new Browser().post("/register", form);
        assertEquals(400, duplicate.status());
        assertTrue(duplicate.body().contains("already registered"));
        assertEquals("1",
                WebApp.queryDatabase("SELECT COUNT(*) FROM members WHERE email = ?", email));

        visitor.logIn(email, Browser.PASSWORD).assertRedirectsTo("/dashboard");
        visitor.get("/dashboard").assertShows("Welcome, Workflow Member");
    }

    @Test
    void workflow2LoginAndLogout() throws Exception {
        Browser member = new Browser();
        assertEquals(400, member.logIn("nimal@bookverse.test", "wrong password").status());
        member.get("/dashboard").assertRedirectsTo("/login?next=%2Fdashboard");
        String before = member.sessionCookie().getValue();

        member.logIn("nimal@bookverse.test", Browser.PASSWORD).assertRedirectsTo("/dashboard");
        String session = member.sessionCookie().getValue();
        assertNotEquals(before, session);
        member.get("/dashboard").assertShows("Welcome, Nimal Perera");

        member.post("/logout").assertRedirectsTo("/home");
        member.useSessionId(session);
        assertEquals(302, member.get("/dashboard").status());
    }

    @Test
    void workflow3Books() throws Exception {
        String id = addBook("Workflow Three", 1);
        Browser visitor = new Browser();
        visitor.get("/books").assertShows("books found", "page 1 of");
        visitor.get("/books/search?q=workflow+three").assertShows("1 book found");
        visitor.get("/books/search?q=workflow+three&category=Science").assertShows("1 book found");
        visitor.get("/books/search?q=workflow+three&category=History")
                .assertShows("0 books found");
        visitor.get("/books/details?id=" + id).assertShows("Workflow Three", "Available: 1 of 1");

        // A book without copies is unavailable: hidden by the filter and not reservable
        String isbn = WebApp.queryDatabase("SELECT isbn FROM books WHERE id = ?", id);
        admin.post("/admin/books", "action", "update", "id", id, "isbn", isbn,
                "title", "Workflow Three B", "author", "Workflow Author", "category", "History",
                "publicationYear", "2021", "totalCopies", "0").assertRedirectsTo("/admin/books");
        assertEquals("Workflow Three B",
                WebApp.queryDatabase("SELECT title FROM books WHERE id = ?", id));
        visitor.get("/books/search?q=workflow+three&available=true").assertShows("0 books found");
        Browser member = Browser.newMember(Browser.newEmail());
        member.get("/books/details?id=" + id).assertShows("No copies in the library", "disabled");

        admin.post("/admin/books", "action", "delete", "id", id)
                .assertRedirectsTo("/admin/books");
        assertEquals("0", WebApp.queryDatabase("SELECT COUNT(*) FROM books WHERE id = ?", id));
    }

    @Test
    void workflow4Reservation() throws Exception {
        String book = addBook("Workflow Four", 1);
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        String memberId = WebApp.queryDatabase(MEMBER_ID, email);
        String[] reserve = {"action", "create", "bookId", book};
        String latest = "SELECT %s FROM reservations WHERE member_id = ? ORDER BY id DESC LIMIT 1";

        member.post("/reservations", reserve).assertRedirectsTo("/reservations");
        member.post("/reservations", reserve);
        member.get("/reservations").assertShows("You already have a reservation for this book");
        assertEquals("1", WebApp.queryDatabase(
                "SELECT COUNT(*) FROM reservations WHERE member_id = ?", memberId));

        String first = WebApp.queryDatabase(latest.formatted("id"), memberId);
        admin.post("/admin/reservations", "action", "approve", "reservationId", first);
        assertEquals("APPROVED", WebApp.queryDatabase(latest.formatted("status"), memberId));
        assertEquals("0", availableCopies(book));

        Browser other = Browser.newMember(Browser.newEmail());
        other.post("/reservations", reserve);
        other.get("/reservations").assertShows("This book is currently not available");

        member.post("/reservations", "action", "cancel", "reservationId", first);
        assertEquals("CANCELLED", WebApp.queryDatabase(latest.formatted("status"), memberId));
        assertEquals("1", availableCopies(book));

        member.post("/reservations", reserve);
        String second = WebApp.queryDatabase(latest.formatted("id"), memberId);
        assertNotEquals(first, second);
        admin.post("/admin/reservations", "action", "reject", "reservationId", second);
        assertEquals("CANCELLED", WebApp.queryDatabase(latest.formatted("status"), memberId));

        // Collecting the approved book fulfils the reservation
        member.post("/reservations", reserve);
        String third = WebApp.queryDatabase(latest.formatted("id"), memberId);
        admin.post("/admin/reservations", "action", "approve", "reservationId", third);
        String activeFigure =
                "stat__value\">(\\d+)</p>\\s*<p class=\"stat__label\">\\s*<a href=\"/bookverse/reservations\"";
        assertEquals("1", member.get("/dashboard").find(activeFigure));
        admin.post("/admin/borrowings", "action", "borrow", "memberId", memberId,
                "bookId", book, "dueDate", Browser.dueDate())
                .assertRedirectsTo("/admin/borrowings");
        assertEquals("FULFILLED", WebApp.queryDatabase(latest.formatted("status"), memberId));
        member.get("/reservations").assertShows("badge--fulfilled\">Fulfilled<");
        admin.get("/admin/reservations").assertShows("badge--fulfilled\">Fulfilled<");
        assertEquals("0", member.get("/dashboard").find(activeFigure));
        assertEquals("0", availableCopies(book));
        admin.post("/admin/borrowings", "action", "return", "borrowingId", WebApp.queryDatabase(
                "SELECT id FROM borrowings WHERE member_id = ?", memberId));

        // Display of an expired reservation; CirculationTest covers the expiry itself
        member.post("/reservations", reserve);
        String fourth = WebApp.queryDatabase(latest.formatted("id"), memberId);
        admin.post("/admin/reservations", "action", "approve", "reservationId", fourth);
        WebApp.updateDatabase("UPDATE reservations SET status = 'EXPIRED' WHERE id = ?",
                Integer.valueOf(fourth));
        member.get("/reservations").assertShows("badge--expired\">Expired<");
        WebApp.updateDatabase("UPDATE books SET available_copies = 1 WHERE id = ?",
                Integer.valueOf(book));
        admin.post("/admin/books", "action", "delete", "id", book);
    }

    @Test
    void workflow5Borrowing() throws Exception {
        String book = addBook("Workflow Five", 2);
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        String memberId = WebApp.queryDatabase(MEMBER_ID, email);
        String column = "SELECT %s FROM borrowings WHERE member_id = ?";

        admin.post("/admin/borrowings", "action", "borrow", "memberId", memberId,
                "bookId", book, "dueDate", Browser.dueDate())
                .assertRedirectsTo("/admin/borrowings");
        assertEquals("1", availableCopies(book));
        assertEquals("BORROWED", WebApp.queryDatabase(column.formatted("status"), memberId));
        assertEquals(Browser.dueDate(),
                WebApp.queryDatabase(column.formatted("due_date"), memberId));
        member.get("/borrowings").assertShows("Workflow Five");

        // Two days late, at 10.00 per day
        WebApp.updateDatabase("UPDATE borrowings SET borrow_date = ?, due_date = ?"
                + " WHERE member_id = ?", LocalDate.now().minusDays(9),
                LocalDate.now().minusDays(2), Integer.valueOf(memberId));
        member.get("/borrowings").assertShows("badge--overdue", "20.00");

        admin.post("/admin/borrowings", "action", "return", "borrowingId",
                WebApp.queryDatabase(column.formatted("id"), memberId));
        assertEquals("RETURNED", WebApp.queryDatabase(column.formatted("status"), memberId));
        assertEquals("20.00", WebApp.queryDatabase(column.formatted("fine_amount"), memberId));
        assertEquals("2", availableCopies(book));
        member.get("/reading-history").assertShows("Workflow Five", "20.00");
        admin.post("/admin/books", "action", "delete", "id", book);
    }

    @Test
    void workflow6Announcements() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        admin.post("/admin/announcements", "action", "create", "title", "Workflow Six",
                "content", "First text", "category", "EVENT", "active", "true")
                .assertRedirectsTo("/admin/announcements");
        member.get("/announcements").assertShows("Workflow Six", "First text");
        String id = WebApp.queryDatabase(
                "SELECT id FROM announcements WHERE title = ?", "Workflow Six");

        admin.post("/admin/announcements", "action", "update", "id", id, "title", "Workflow Six",
                "content", "Second text", "category", "EVENT", "active", "true");
        Page updated = member.get("/announcements");
        updated.assertShows("Second text");
        assertFalse(updated.body().contains("First text"));

        // An unchecked checkbox sends no parameter: this deactivates the announcement
        admin.post("/admin/announcements", "action", "update", "id", id, "title", "Workflow Six",
                "content", "Second text", "category", "EVENT");
        assertEquals("FALSE",
                WebApp.queryDatabase("SELECT active FROM announcements WHERE id = ?", id));
        assertFalse(member.get("/announcements").body().contains("Workflow Six"));
        admin.get("/admin/announcements").assertShows("Workflow Six");
        admin.post("/admin/announcements", "action", "delete", "id", id);
    }

    @Test
    void workflow7Authorization() throws Exception {
        String book = addBook("Workflow Seven", 1);
        String[] deletion = {"action", "delete", "id", book};
        Browser member = Browser.newMember(Browser.newEmail());
        List<String> managed = List.of("/admin/dashboard", "/admin/books", "/admin/categories",
                "/admin/members", "/admin/reservations", "/admin/borrowings",
                "/admin/announcements");
        for (String path : managed) {
            assertEquals(403, member.get(path).status(), path);
            assertEquals(302, new Browser().get(path).status(), path);
            assertEquals(200, admin.get(path).status(), path);
        }
        for (String path : List.of("/dashboard", "/reservations", "/borrowings",
                "/reading-history", "/profile")) {
            assertEquals(302, new Browser().get(path).status(), path);
        }
        assertEquals(403, member.post("/admin/books", deletion).status());
        new Browser().post("/admin/books", deletion).assertRedirectsTo("/login");
        assertEquals("1", WebApp.queryDatabase("SELECT COUNT(*) FROM books WHERE id = ?", book));

        admin.post("/admin/books", deletion).assertRedirectsTo("/admin/books");
        assertEquals("0", WebApp.queryDatabase("SELECT COUNT(*) FROM books WHERE id = ?", book));
    }
}
