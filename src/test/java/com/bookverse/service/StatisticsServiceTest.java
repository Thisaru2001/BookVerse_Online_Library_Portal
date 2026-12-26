package com.bookverse.service;

import com.bookverse.TestPortal;
import com.bookverse.beans.LibraryStatistics;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.model.ActivityType;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatisticsServiceTest {

    @Test
    void figuresFollowTheData() {
        try (TestPortal portal = new TestPortal()) {
            MemberBean admin = portal.admin();
            int nimal = portal.nimal().getId();
            LibraryStatistics before = portal.services.statistics().getStatistics();
            assertEquals(18, before.getBooks());
            assertEquals(6, before.getCategories());
            assertEquals(2, before.getMembers()); // Without the administrator
            assertEquals(before.getCopies(), before.getAvailableCopies());

            int returned = portal.services.borrowings().borrowBook(admin, nimal, 1).getId();
            portal.services.borrowings().returnBook(admin, returned);
            portal.services.borrowings().borrowBook(admin, nimal, 2);
            portal.services.reservations().reserve(portal.nimal(), 3);
            LibraryStatistics after = portal.services.statistics().getStatistics();
            assertEquals(1, after.getCurrentBorrowings());
            assertEquals(0, after.getOverdueBorrowings());
            assertEquals(1, after.getActiveReservations());
            assertEquals(before.getAvailableCopies() - 1, after.getAvailableCopies());

            portal.clock.advance(Duration.ofDays(15));
            assertEquals(1, portal.services.statistics().getStatistics().getOverdueBorrowings());
        }
    }

    @Test
    void activitiesCoverAllEventsAndAreForAdministrators() {
        try (TestPortal portal = new TestPortal()) {
            MemberBean admin = portal.admin();
            int loan = portal.services.borrowings()
                    .borrowBook(admin, portal.nimal().getId(), 1).getId();
            portal.services.borrowings().returnBook(admin, loan);
            portal.services.reservations().reserve(portal.nimal(), 3);

            var activities = portal.services.statistics().getRecentActivities(admin);

            assertEquals(5, activities.size()); // Including the two demo registrations
            assertEquals(Set.of(ActivityType.values()), activities.stream()
                    .map(activity -> activity.getType()).collect(Collectors.toSet()));
            assertThrows(AccessDeniedException.class, () ->
                    portal.services.statistics().getRecentActivities(portal.nimal()));
        }
    }
}
