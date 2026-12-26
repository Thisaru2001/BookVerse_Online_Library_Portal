package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(WebApp.class)
class AdminWebTest {

    private Browser admin;

    @BeforeEach
    void logIn() throws Exception {
        admin = Browser.admin();
    }

    @Test
    void dashboardShowsFigures() throws Exception {
        Page page = admin.get("/admin/dashboard");
        page.assertShows("Active reservations", "Overdue loans", "database connected");
        // Creating a member adds one to the figure and an entry to the activities
        String figure = "stat__value\">(\\d+)</p>\\s*<p class=\"stat__label\">\\s*<a href=\"/bookverse/admin/members\"";
        int before = Integer.parseInt(page.find(figure));
        Browser.newMember(Browser.newEmail());
        Page afterwards = admin.get("/admin/dashboard");
        assertEquals(before + 1, Integer.parseInt(afterwards.find(figure)));
        afterwards.find("(Test Member</strong>\\s*registered)");
    }

    @Test
    void addsEditsAndDeletesABook() throws Exception {
        admin.post("/admin/books", "action", "create", "isbn", "0-306-40615-2",
                "title", "Tom & <Jerry>", "author", "Author", "category", "Fiction",
                "publicationYear", "1999", "totalCopies", "2").assertRedirectsTo("/admin/books");
        Page list = admin.get("/admin/books?q=jerry");
        list.assertShows("The book was saved.", "1 book found", "Tom &amp; &lt;Jerry&gt;");
        String id = list.find("Tom &amp;.*?action=edit&amp;id=(\\d+)");

        admin.get("/admin/books?action=edit&id=" + id)
                .assertShows("Edit book", "value=\"0306406152\"", "<option selected>Fiction");
        admin.post("/admin/books", "action", "update", "id", id, "isbn", "0306406152",
                "title", "Renamed", "author", "Author", "category", "History",
                "publicationYear", "1999", "totalCopies", "3").assertRedirectsTo("/admin/books");
        admin.get("/books/details?id=" + id).assertShows("Renamed", "History", "3 of 3");

        admin.post("/admin/books", "action", "delete", "id", id)
                .assertRedirectsTo("/admin/books");
        assertEquals(404, admin.get("/books/details?id=" + id).status());
    }

    @Test
    void rejectedBookFormKeepsInputAndExplains() throws Exception {
        Page invalid = admin.post("/admin/books", "action", "create", "isbn", "123",
                "title", "Kept", "author", "", "category", "Fiction",
                "publicationYear", "2000", "totalCopies", "-1");
        assertEquals(400, invalid.status());
        assertTrue(invalid.body().contains("value=\"Kept\""));
        assertTrue(invalid.body().contains("must be a 10 or 13 digit ISBN"));
        assertTrue(invalid.body().contains("is required"));

        Page notANumber = admin.post("/admin/books", "action", "create",
                "publicationYear", "soon", "totalCopies", "");
        assertEquals(400, notANumber.status());
        assertTrue(notANumber.body().contains("must be a whole number"));

        Page duplicate = admin.post("/admin/books", "action", "create",
                "isbn", "9780547928227", "title", "Copy", "author", "A", "category", "Fantasy",
                "publicationYear", "2012", "totalCopies", "1");
        assertEquals(400, duplicate.status());
        assertTrue(duplicate.body().contains("A book with this ISBN already exists"));
    }

    @Test
    void managesCategories() throws Exception {
        admin.post("/admin/categories", "action", "create", "name", "Poetry")
                .assertRedirectsTo("/admin/categories");
        Page list = admin.get("/admin/categories");
        String id = list.find("Poetry</td>.*?action=edit&amp;id=(\\d+)");
        admin.get("/admin/categories?action=edit&id=" + id)
                .assertShows("Edit category", "value=\"Poetry\"");

        Page duplicate = admin.post("/admin/categories", "action", "create", "name", "Poetry");
        assertEquals(400, duplicate.status());
        assertTrue(duplicate.body().contains("already exists"));

        admin.post("/admin/categories", "action", "update", "id", id, "name", "Sonnets")
                .assertRedirectsTo("/admin/categories");
        admin.post("/admin/categories", "action", "delete", "id", id);
        Page afterwards = admin.get("/admin/categories");
        afterwards.assertShows("The category was deleted.");
        assertFalse(afterwards.body().contains("Sonnets"));
    }

    @Test
    void deactivatedMemberLosesTheRunningSession() throws Exception {
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        String id = admin.get("/admin/members")
                .find(email + "</td>.*?name=\"memberId\" value=\"(\\d+)\"");

        admin.post("/admin/members", "action", "deactivate", "memberId", id)
                .assertRedirectsTo("/admin/members");
        member.get("/dashboard").assertRedirectsTo("/login?next=%2Fdashboard");
        assertEquals(400, member.logIn(email, Browser.PASSWORD).status());

        admin.post("/admin/members", "action", "activate", "memberId", id);
        member.logIn(email, Browser.PASSWORD).assertRedirectsTo("/dashboard");
    }

    @Test
    void administratorCannotDeactivateThemselves() throws Exception {
        admin.get("/admin/members").assertShows("Your own account");
        // The page offers no button for this, but a request can still be made up
        admin.post("/admin/members", "action", "deactivate", "memberId", "1");

        admin.get("/admin/members").assertShows("You cannot deactivate your own account");
    }

    @Test
    void rejectsAReservation() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        member.post("/reservations", "action", "create", "bookId", "1");
        String id = member.get("/reservations").find("name=\"reservationId\" value=\"(\\d+)\"");

        admin.post("/admin/reservations", "action", "reject", "reservationId", id)
                .assertRedirectsTo("/admin/reservations");
        member.get("/reservations").assertShows("Cancelled");
        admin.post("/admin/reservations", "action", "approve", "reservationId", id);
        admin.get("/admin/reservations")
                .assertShows("A reservation cannot change from CANCELLED to APPROVED");
    }

    @Test
    void lendingFormAcceptsDueDatesOnlyWithinTheLongestLoan() throws Exception {
        LocalDate today = LocalDate.now();
        admin.get("/admin/borrowings").assertShows("A loan can last up to 60 days",
                "min=\"" + today.plusDays(1) + "\"", "max=\"" + today.plusDays(60) + "\"");
        // The limits of the date field can be bypassed, those of the service cannot
        String email = Browser.newEmail();
        Browser.newMember(email);
        String memberId = WebApp.queryDatabase("SELECT id FROM members WHERE email = ?", email);
        for (LocalDate invalid : new LocalDate[] {today, today.plusDays(61)}) {
            Page rejected = admin.post("/admin/borrowings", "action", "borrow", "memberId",
                    memberId, "bookId", "5", "dueDate", invalid.toString());
            assertEquals(400, rejected.status());
            assertTrue(rejected.body().contains("must be between tomorrow and "
                    + today.plusDays(60)));
        }
    }

    @Test
    void draftsBecomePublicWhenPublished() throws Exception {
        admin.post("/admin/announcements", "action", "create", "title", "Holiday closure",
                "content", "Closed next week.", "category", "MAINTENANCE")
                .assertRedirectsTo("/admin/announcements");
        String id = admin.get("/admin/announcements")
                .find("Holiday closure.*?action=edit&amp;id=(\\d+)");
        assertFalse(new Browser().get("/announcements").body().contains("Holiday closure"));

        admin.get("/admin/announcements?action=edit&id=" + id)
                .assertShows("Closed next week.", "value=\"MAINTENANCE\" selected");
        admin.post("/admin/announcements", "action", "update", "id", id, "title",
                "Holiday closure", "content", "Closed.", "category", "MAINTENANCE",
                "active", "true").assertRedirectsTo("/admin/announcements");
        new Browser().get("/announcements").assertShows("Holiday closure");

        admin.post("/admin/announcements", "action", "delete", "id", id);
        assertFalse(new Browser().get("/announcements").body().contains("Holiday closure"));
        Page invalid = admin.post("/admin/announcements", "action", "create", "category", "NONE");
        assertEquals(400, invalid.status());
        assertTrue(invalid.body().contains("must be one of"));
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        assertEquals(400, admin.get("/admin/books?action=unknown").status());
        assertEquals(400, admin.get("/admin/books?action=edit&id=x").status());
        assertEquals(404, admin.get("/admin/books?action=edit&id=999999").status());
        assertEquals(400, admin.post("/admin/members", "action", "promote").status());
        assertEquals(404, admin.post("/admin/borrowings", "action", "return",
                "borrowingId", "999999").status());
        assertEquals(404, admin.get("/admin/unknown").status());
    }
}
