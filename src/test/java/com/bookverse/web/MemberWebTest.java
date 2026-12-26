package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(WebApp.class)
class MemberWebTest {

    private Browser admin;
    private String title;
    private String bookId;

    /** Adds a book with one copy that only this test uses. */
    @BeforeEach
    void addBook() throws Exception {
        String isbn = String.valueOf(
                ThreadLocalRandom.current().nextLong(1_000_000_000_000L, 10_000_000_000_000L));
        title = "Member Test " + isbn;
        admin = Browser.admin();
        admin.post("/admin/books", "action", "create", "isbn", isbn, "title", title,
                "author", "Author", "category", "Science", "publicationYear", "2020",
                "totalCopies", "1").assertRedirectsTo("/admin/books");
        bookId = admin.get("/books/search?q=" + isbn).find("details\\?id=(\\d+)");
    }

    @Test
    void publicPagesNeedNoLogin() throws Exception {
        Browser visitor = new Browser();
        visitor.get("/home").assertShows("Welcome to BookVerse", "Register");
        visitor.get("/books").assertShows("A Brief History of Time", "page 1 of ");
        visitor.get("/announcements").assertShows("Monthly reading circle");
        visitor.get("/books/details?id=" + bookId).assertShows(title, "Log in to reserve");
    }

    @Test
    void searchesByTitleAuthorIsbnAndCategory() throws Exception {
        Browser visitor = new Browser();
        for (String query : new String[] {
                "q=hobbit", "q=TOLKIEN", "q=978-0-547-92822-7", "category=Fantasy",
                "q=hobbit&category=Fantasy&available=true"}) {
            Page page = visitor.get("/books/search?" + query);
            page.assertShows("1 book found", "The Hobbit");
        }
        visitor.get("/books/search?q=hobbit&category=Science").assertShows("0 books found");
        visitor.get("/books/search?q=" + Browser.encode("' OR '1'='1"))
                .assertShows("0 books found");
        // The keyword is shown again, but never as markup
        Page script = visitor.get("/books/search?q=" + Browser.encode("\"><script>alert(1)"));
        assertFalse(script.body().contains("<script>alert"));
        visitor.get("/books/search").assertShows("A Brief History of Time");
    }

    @Test
    void memberReservesAndCancels() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        member.get("/books/details?id=" + bookId).assertShows("Reserve</button>");

        member.post("/reservations", "action", "create", "bookId", bookId)
                .assertRedirectsTo("/reservations");
        Page list = member.get("/reservations");
        list.assertShows("The book was reserved.", title, "Pending", "value=\"cancel\"");
        member.get("/dashboard").find("stat__value\">(1)</p>\\s*<p class=\"stat__label\">\\s*<a href=\"/bookverse/reservations\"");
        member.get("/books/details?id=" + bookId)
                .assertShows("disabled", "You already have a reservation for this book");

        member.post("/reservations", "action", "create", "bookId", bookId)
                .assertRedirectsTo("/reservations");
        member.get("/reservations").assertShows("You already have a reservation for this book");

        String reservationId = list.find("name=\"reservationId\" value=\"(\\d+)\"");
        Browser other = Browser.newMember(Browser.newEmail());
        assertEquals(403, other.post("/reservations", "action", "cancel",
                "reservationId", reservationId).status());

        member.post("/reservations", "action", "cancel", "reservationId", reservationId)
                .assertRedirectsTo("/reservations");
        Page cancelled = member.get("/reservations");
        cancelled.assertShows("The reservation was cancelled.", "Cancelled");
        assertFalse(cancelled.body().contains("value=\"cancel\""));
    }

    @Test
    void approvedReservationIsBorrowedReturnedAndListedInHistory() throws Exception {
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        member.post("/reservations", "action", "create", "bookId", bookId);
        String reservationId = member.get("/reservations")
                .find("name=\"reservationId\" value=\"(\\d+)\"");
        admin.post("/admin/reservations", "action", "approve", "reservationId", reservationId)
                .assertRedirectsTo("/admin/reservations");
        admin.get("/admin/reservations").assertShows("The reservation was approved.", title);
        member.get("/reservations").assertShows("Approved");

        String memberId = admin.get("/admin/borrowings")
                .find("<option value=\"(\\d+)\">Test Member \\(" + email);
        admin.post("/admin/borrowings", "action", "borrow", "dueDate", Browser.dueDate(), "memberId", memberId,
                "bookId", bookId).assertRedirectsTo("/admin/borrowings");
        String borrowingId = admin.get("/admin/borrowings").find(
                title + "</td>.*?name=\"borrowingId\" value=\"(\\d+)\"");
        member.get("/borrowings").assertShows(title, "badge--borrowed", "0.00");
        member.get("/books/details?id=" + bookId).assertShows("disabled", "All copies are on loan or held");
        assertFalse(member.get("/reading-history").body().contains(title));

        // Moves the loan into the past: it was due three days ago
        WebApp.updateDatabase("UPDATE borrowings SET borrow_date = DATEADD(DAY, -10, CURRENT_DATE),"
                + " due_date = DATEADD(DAY, -3, CURRENT_DATE) WHERE id = ?",
                Integer.valueOf(borrowingId));
        member.get("/borrowings").assertShows("badge--overdue", "30.00");
        admin.get("/admin/borrowings?overdue=true").assertShows(title, "badge--overdue");

        admin.post("/admin/borrowings", "action", "return", "borrowingId", borrowingId)
                .assertRedirectsTo("/admin/borrowings");
        assertFalse(member.get("/borrowings").body().contains(title));
        member.get("/reading-history").assertShows(title, "30.00");
        member.get("/books/details?id=" + bookId).assertShows("1 of 1");

        admin.post("/admin/borrowings", "action", "return", "borrowingId", borrowingId);
        admin.get("/admin/borrowings").assertShows("already been returned");
    }

    @Test
    void lentBookCannotBeReservedOrLentAgain() throws Exception {
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        String memberId = admin.get("/admin/borrowings")
                .find("<option value=\"(\\d+)\">Test Member \\(" + email);
        String[] loan = {"action", "borrow", "dueDate", Browser.dueDate(), "memberId", memberId, "bookId", bookId};
        admin.post("/admin/borrowings", loan);

        admin.post("/admin/borrowings", loan);
        admin.get("/admin/borrowings").assertShows("This book is currently not available");
        member.post("/reservations", "action", "create", "bookId", bookId);
        member.get("/reservations").assertShows("This book is currently not available");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "?id=", "?id=abc", "?id=-1", "?id=0", "?id=99999999999"})
    void malformedIdIsABadRequest(String query) throws Exception {
        assertEquals(400, new Browser().get("/books/details" + query).status());
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        assertEquals(404, member.get("/books/details?id=999999").status());
        assertEquals(404, member.get("/no-such-page").status());
        assertEquals(405, member.post("/books").status());
        assertEquals(400, member.post("/reservations").status());
        assertEquals(400, member.post("/reservations", "action", "approve").status());
        assertEquals(400, member.post("/reservations", "action", "create").status());
        assertEquals(404, member.post("/reservations", "action", "create",
                "bookId", "999999").status());
        assertEquals(404, member.get("/WEB-INF/views/admin/books.jsp").status());
    }
}
