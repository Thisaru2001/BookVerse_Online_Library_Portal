package com.bookverse.service;

import com.bookverse.TestPortal;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ValidationException;
import com.bookverse.model.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberServiceTest {

    private static final String PASSWORD = "correct horse";

    private TestPortal portal;
    private MemberService members;
    private AuthenticationService authentication;

    @BeforeEach
    void open() {
        portal = new TestPortal();
        members = portal.services.members();
        authentication = portal.services.authentication();
    }

    @AfterEach
    void close() {
        portal.close();
    }

    private static MemberBean details(String email) {
        MemberBean details = new MemberBean();
        details.setFullName("Kamal Fernando");
        details.setEmail(email);
        return details;
    }

    @Test
    void registeredMemberCanLogIn() {
        MemberBean registered = members.register(details(" Kamal@Example.com "), PASSWORD);

        assertTrue(registered.getId() > 0);
        assertEquals("kamal@example.com", registered.getEmail());
        assertTrue(registered.isActive());
        assertNotNull(registered.getCreatedAt());
        assertNull(registered.getPasswordHash());
        assertEquals(registered,
                authentication.authenticate("KAMAL@example.com", PASSWORD).orElseThrow());
    }

    @Test
    void registrationCannotGrantAdminRole() {
        MemberBean details = details("kamal@example.com");
        details.setRole(UserRole.ADMIN.name());

        assertEquals("MEMBER", members.register(details, PASSWORD).getRole());
    }

    @Test
    void rejectsExistingEmailInAnyCase() {
        assertThrows(BusinessRuleException.class,
                () -> members.register(details("Nimal@BookVerse.test"), PASSWORD));
        assertEquals(3, members.getAllMembers(portal.admin()).size());
    }

    @Test
    void reportsAllInvalidFields() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> members.register(new MemberBean(), "short"));

        assertEquals(Set.of("fullName", "email", "password"), e.getErrors().keySet());
    }

    @Test
    void rejectsPasswordsThatBcryptWouldCut() {
        assertThrows(ValidationException.class,
                () -> members.register(details("kamal@example.com"), "x".repeat(73)));
        assertTrue(authentication.authenticate(TestPortal.ADMIN_EMAIL, "x".repeat(73)).isEmpty());
    }

    @Test
    void rejectsWrongCredentials() {
        assertTrue(authentication.authenticate(TestPortal.ADMIN_EMAIL, "wrong").isEmpty());
        assertTrue(authentication.authenticate("nobody@example.com", PASSWORD).isEmpty());
        assertTrue(authentication.authenticate(null, null).isEmpty());
        assertTrue(authentication.authenticate("' OR '1'='1", "' OR '1'='1").isEmpty());
    }

    @Test
    void deactivatedMemberIsLockedOutAtOnce() {
        MemberBean nimal = portal.nimal(); // As kept in a session from before
        members.setActive(portal.admin(), nimal.getId(), false);

        assertTrue(authentication.authenticate(nimal.getEmail(), TestPortal.MEMBER_PASSWORD)
                .isEmpty());
        assertThrows(AccessDeniedException.class, () -> members.getMember(nimal, nimal.getId()));
    }

    @Test
    void membersSeeAndChangeOnlyThemselves() {
        MemberBean nimal = portal.nimal();
        MemberBean amara = portal.amara();
        MemberBean changes = details("ignored@example.com");
        changes.setId(nimal.getId());

        assertThrows(AccessDeniedException.class, () -> members.getMember(nimal, amara.getId()));
        assertThrows(AccessDeniedException.class, () -> members.updateProfile(amara, changes));
        assertThrows(AccessDeniedException.class, () -> members.getAllMembers(nimal));
        assertThrows(AccessDeniedException.class, () -> members.getNewestMembers(nimal, 5));

        MemberBean updated = members.updateProfile(nimal, changes);
        assertEquals("Kamal Fernando", updated.getFullName());
        assertEquals("nimal@bookverse.test", updated.getEmail());
        assertNull(updated.getPasswordHash());
    }

    @Test
    void changesPasswordAfterConfirmation() {
        MemberBean nimal = portal.nimal();

        assertThrows(ValidationException.class,
                () -> members.changePassword(nimal, "wrong", PASSWORD));
        members.changePassword(nimal, TestPortal.MEMBER_PASSWORD, PASSWORD);

        assertTrue(authentication.authenticate(nimal.getEmail(), PASSWORD).isPresent());
        assertTrue(authentication.authenticate(nimal.getEmail(), TestPortal.MEMBER_PASSWORD)
                .isEmpty());
    }
}
