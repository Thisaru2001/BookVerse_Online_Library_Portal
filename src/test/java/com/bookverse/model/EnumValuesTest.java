package com.bookverse.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Pins the constant names, because they are stored as text and must not change silently. */
class EnumValuesTest {

    private static List<String> namesOf(Enum<?>[] constants) {
        return Arrays.stream(constants).map(Enum::name).toList();
    }

    @Test
    void bookStatusFollowsTheCopies() {
        assertEquals(BookStatus.AVAILABLE, BookStatus.of(2, true));
        assertEquals(BookStatus.UNAVAILABLE, BookStatus.of(2, false));
        assertEquals(BookStatus.NO_COPIES, BookStatus.of(0, false));
    }

    @Test
    void userRoles() {
        assertEquals(List.of("MEMBER", "ADMIN"), namesOf(UserRole.values()));
    }

    @Test
    void reservationStatuses() {
        assertEquals(List.of("PENDING", "APPROVED", "CANCELLED", "FULFILLED", "EXPIRED"),
                namesOf(ReservationStatus.values()));
    }

    @Test
    void reservationStatusChanges() {
        // Each status with those that may follow it; the last three are final
        Map<ReservationStatus, Set<ReservationStatus>> allowed = Map.of(
                ReservationStatus.PENDING, Set.of(ReservationStatus.APPROVED,
                        ReservationStatus.CANCELLED, ReservationStatus.FULFILLED),
                ReservationStatus.APPROVED, Set.of(ReservationStatus.CANCELLED,
                        ReservationStatus.FULFILLED, ReservationStatus.EXPIRED));
        for (ReservationStatus from : ReservationStatus.values()) {
            for (ReservationStatus to : ReservationStatus.values()) {
                assertEquals(allowed.getOrDefault(from, Set.of()).contains(to),
                        from.canChangeTo(to), from + " to " + to);
            }
            assertEquals(allowed.containsKey(from), from.isActive());
        }
    }

    @Test
    void borrowingStatuses() {
        assertEquals(List.of("BORROWED", "RETURNED", "OVERDUE"),
                namesOf(BorrowingStatus.values()));
    }

    @Test
    void announcementCategories() {
        assertEquals(List.of("GENERAL", "EVENT", "NEW_ARRIVAL", "MAINTENANCE"),
                namesOf(AnnouncementCategory.values()));
    }
}
