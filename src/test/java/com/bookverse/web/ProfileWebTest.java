package com.bookverse.web;

import com.bookverse.web.Browser.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(WebApp.class)
class ProfileWebTest {

    @Test
    void profileIsForEveryLoggedInUser() throws Exception {
        new Browser().get("/profile").assertRedirectsTo("/login?next=%2Fprofile");
        Browser.newMember(Browser.newEmail()).get("/profile").assertShows("Member since");
        Browser.admin().get("/profile").assertShows("Admin since", "admin@bookverse.test");
    }

    @Test
    void changesDetailsButNotEmailOrRole() throws Exception {
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        member.post("/profile", "action", "update", "fullName", "New Name", "phone", "0771234567",
                "id", "1", "email", "other@example.com", "role", "ADMIN")
                .assertRedirectsTo("/profile");
        member.get("/profile").assertShows("Your profile was saved.", "value=\"New Name\"",
                "value=\"0771234567\"", email, "Member since");

        Page invalid = member.post("/profile", "action", "update", "fullName", "",
                "phone", "call me");
        assertEquals(400, invalid.status());
        assertTrue(invalid.body().contains("Full name is required"));
        assertTrue(invalid.body().contains("Phone must be a valid phone number"));
        assertTrue(invalid.body().contains(email));
        assertEquals(400, member.post("/profile").status());
    }

    @Test
    void changesPassword() throws Exception {
        String email = Browser.newEmail();
        Browser member = Browser.newMember(email);
        Page wrong = member.post("/profile", "action", "password", "currentPassword", "wrong",
                "password", "brand new one", "confirmPassword", "brand new one");
        assertEquals(400, wrong.status());
        assertTrue(wrong.body().contains("Current password is not correct"));
        Page mismatch = member.post("/profile", "action", "password", "currentPassword",
                Browser.PASSWORD, "password", "brand new one", "confirmPassword", "other");
        assertEquals(400, mismatch.status());
        assertFalse(mismatch.body().contains("brand new one"));

        member.post("/profile", "action", "password", "currentPassword", Browser.PASSWORD,
                "password", "brand new one", "confirmPassword", "brand new one")
                .assertRedirectsTo("/profile");
        assertEquals(400, new Browser().logIn(email, Browser.PASSWORD).status());
        new Browser().logIn(email, "brand new one").assertRedirectsTo("/dashboard");
    }

    @Test
    void dashboardShowsRecentlyViewedBooksLatestFirst() throws Exception {
        Browser member = Browser.newMember(Browser.newEmail());
        assertFalse(member.get("/dashboard").body().contains("Recently viewed"));

        for (int id : new int[] {1, 2, 3, 4, 5, 2}) {
            assertEquals(200, member.get("/books/details?id=" + id).status());
        }

        member.get("/dashboard").find("(Recently viewed.*details\\?id=2\".*details\\?id=5\""
                + ".*details\\?id=4\".*details\\?id=3\")");
        assertFalse(member.get("/dashboard").body().contains("details?id=1\""));
    }
}
