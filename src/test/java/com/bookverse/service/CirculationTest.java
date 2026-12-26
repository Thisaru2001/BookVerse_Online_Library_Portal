package com.bookverse.service;

import com.bookverse.TestPortal;
import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ConfigurationException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Covers reservations, loans, returns and fines, which share the copy counts of a book. */
class CirculationTest {

    private TestPortal portal;
    private ReservationService reservations;
    private BorrowingService borrowings;
    private MemberBean admin;
    private MemberBean nimal;
    private MemberBean amara;
    private int bookId;

    @BeforeEach
    void open() {
        portal = new TestPortal();
        reservations = portal.services.reservations();
        borrowings = portal.services.borrowings();
        admin = portal.admin();
        nimal = portal.nimal();
        amara = portal.amara();
        bookId = portal.addBook("9780306406157", 1).getId();
    }

    @AfterEach
    void close() {
        portal.close();
    }

    private String statusOf(ReservationBean reservation) {
        return reservations.getAllReservations(admin).stream()
                .filter(reservation::equals).findFirst().orElseThrow().getStatus();
    }

    @Test
    void createsPendingReservation() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);

        assertEquals("PENDING", reservation.getStatus());
        assertEquals(LocalDateTime.of(2026, 1, 15, 10, 0), reservation.getReservationDate());
        assertEquals(List.of(reservation),
                reservations.getReservationsByMember(nimal, nimal.getId()));
        assertEquals(1, portal.availableCopies(bookId));
    }

    @Test
    void preventsDuplicateActiveReservation() {
        ReservationBean first = reservations.reserve(nimal, bookId);
        assertThrows(BusinessRuleException.class, () -> reservations.reserve(nimal, bookId));

        reservations.reserve(amara, bookId); // Other members are not affected
        reservations.cancel(nimal, first.getId());
        reservations.reserve(nimal, bookId); // Allowed again after cancelling
    }

    @Test
    void cannotReserveUnavailableOrUnknownBook() {
        borrowings.borrowBook(nimal, nimal.getId(), bookId);

        assertThrows(BusinessRuleException.class, () -> reservations.reserve(amara, bookId));
        assertThrows(NotFoundException.class, () -> reservations.reserve(amara, 9999));
    }

    @Test
    void approvalHoldsACopyAndCancellingReleasesIt() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);

        ReservationBean approved = reservations.approve(admin, reservation.getId());
        assertEquals(LocalDateTime.of(2026, 1, 18, 10, 0), approved.getExpiryDate());
        assertEquals(0, portal.availableCopies(bookId));
        assertThrows(BusinessRuleException.class,
                () -> borrowings.borrowBook(amara, amara.getId(), bookId));

        reservations.cancel(nimal, reservation.getId());
        assertEquals(1, portal.availableCopies(bookId));
    }

    @Test
    void rejectsInvalidStatusTransitions() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);
        int id = reservation.getId();
        reservations.approve(admin, id);
        assertThrows(BusinessRuleException.class, () -> reservations.approve(admin, id));

        reservations.cancel(nimal, id);
        assertThrows(BusinessRuleException.class, () -> reservations.cancel(nimal, id));
        assertThrows(BusinessRuleException.class, () -> reservations.approve(admin, id));
        assertEquals("CANCELLED", statusOf(reservation));
        assertEquals(1, portal.availableCopies(bookId));
    }

    @Test
    void failedApprovalChangesNothing() {
        ReservationBean first = reservations.reserve(nimal, bookId);
        ReservationBean second = reservations.reserve(amara, bookId);
        reservations.approve(admin, first.getId());

        assertThrows(BusinessRuleException.class,
                () -> reservations.approve(admin, second.getId()));
        assertEquals("PENDING", statusOf(second));
        assertEquals(0, portal.availableCopies(bookId));
    }

    @Test
    void uncollectedReservationExpires() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);
        reservations.approve(admin, reservation.getId());

        portal.clock.advance(Duration.ofDays(3));
        assertEquals(0, reservations.expireLapsedReservations());
        portal.clock.advance(Duration.ofSeconds(1));
        assertEquals(1, reservations.expireLapsedReservations());

        assertEquals("EXPIRED", statusOf(reservation));
        assertEquals(1, portal.availableCopies(bookId));
    }

    @Test
    void reservationsAreProtected() {
        int id = reservations.reserve(nimal, bookId).getId();

        assertThrows(AccessDeniedException.class, () -> reservations.approve(nimal, id));
        assertThrows(AccessDeniedException.class, () -> reservations.cancel(amara, id));
        assertThrows(AccessDeniedException.class,
                () -> reservations.getReservationsByMember(amara, nimal.getId()));
        assertThrows(AccessDeniedException.class, () -> reservations.reserve(null, bookId));
    }

    @Test
    void borrowingTakesACopy() {
        BorrowingBean loan = borrowings.borrowBook(nimal, nimal.getId(), bookId);

        assertEquals("BORROWED", loan.getStatus());
        assertEquals(LocalDate.of(2026, 1, 15), loan.getBorrowDate());
        assertEquals(LocalDate.of(2026, 1, 29), loan.getDueDate());
        assertEquals(List.of(loan), borrowings.getBorrowingsByMember(nimal, nimal.getId()));
        assertEquals(0, portal.availableCopies(bookId));
        assertThrows(BusinessRuleException.class,
                () -> borrowings.borrowBook(amara, amara.getId(), bookId));
    }

    @Test
    void borrowingUsesTheHeldCopyAndFulfilsTheReservation() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);
        reservations.approve(admin, reservation.getId());

        borrowings.borrowBook(nimal, nimal.getId(), bookId);

        assertEquals(0, portal.availableCopies(bookId));
        assertEquals("FULFILLED", statusOf(reservation));
        portal.clock.advance(Duration.ofDays(10));
        assertEquals(0, reservations.expireLapsedReservations());
        assertEquals("FULFILLED", statusOf(reservation)); // The deadline no longer matters
        assertEquals(0, portal.availableCopies(bookId));
        assertEquals(List.of(), reservations.getActiveReservations(nimal, nimal.getId()));
        assertThrows(BusinessRuleException.class,
                () -> reservations.cancel(nimal, reservation.getId()));
    }

    @Test
    void borrowingAlsoFulfilsAReservationThatIsStillPending() {
        ReservationBean reservation = reservations.reserve(nimal, bookId);
        borrowings.borrowBook(admin, nimal.getId(), bookId);

        assertEquals("FULFILLED", statusOf(reservation));
        assertEquals(0, portal.availableCopies(bookId));
    }

    @Test
    void longestLoanIsConfigurable() {
        try (TestPortal other = new TestPortal("jdbc:h2:mem:max-loan", 20)) {
            BorrowingService loans = other.services.borrowings();
            LocalDate latest = LocalDate.of(2026, 2, 4); // 20 days after 15 January
            assertEquals(latest, loans.latestDueDate());
            int book = other.addBook("9780306406157", 1).getId();
            int member = other.nimal().getId();
            assertThrows(ValidationException.class, () ->
                    loans.borrowBook(other.admin(), member, book, latest.plusDays(1)));
            loans.borrowBook(other.admin(), member, book, latest);
        }
        // Shorter than the usual loan of 14 days: refused at startup, not at the first loan
        assertThrows(ConfigurationException.class,
                () -> new TestPortal("jdbc:h2:mem:max-loan-invalid", 13));
    }

    @Test
    void returnMakesTheCopyAvailableOnce() {
        int id = borrowings.borrowBook(nimal, nimal.getId(), bookId).getId();
        assertThrows(AccessDeniedException.class, () -> borrowings.returnBook(nimal, id));

        BorrowingBean returned = borrowings.returnBook(admin, id);

        assertEquals("RETURNED", returned.getStatus());
        assertEquals(LocalDate.of(2026, 1, 15), returned.getReturnDate());
        assertEquals(new BigDecimal("0.00"), returned.getFineAmount());
        assertEquals(1, portal.availableCopies(bookId));
        assertThrows(BusinessRuleException.class, () -> borrowings.returnBook(admin, id));
        assertEquals(1, portal.availableCopies(bookId));
    }

    @Test
    void fineIsDailyRateTimesDaysLate() {
        BorrowingBean loan = borrowings.borrowBook(nimal, nimal.getId(), bookId);

        portal.clock.advance(Duration.ofDays(14)); // The due date itself is still free
        assertEquals(new BigDecimal("0.00"), borrowings.calculateFine(loan));
        portal.clock.advance(Duration.ofDays(3));
        assertEquals(new BigDecimal("30.00"), borrowings.calculateFine(loan));

        borrowings.returnBook(admin, loan.getId());
        portal.clock.advance(Duration.ofDays(5)); // No longer grows after the return
        BorrowingBean stored = borrowings.getBorrowingsByMember(nimal, nimal.getId()).get(0);
        assertEquals(new BigDecimal("30.00"), stored.getFineAmount());
        assertEquals(new BigDecimal("30.00"), borrowings.calculateFine(stored));
    }

    @Test
    void dueDateMustBeInThePermittedPeriod() {
        LocalDate latest = borrowings.latestDueDate();
        for (LocalDate invalid : List.of(latest.minusDays(60), latest.minusDays(61),
                latest.plusDays(1))) {
            ValidationException error = assertThrows(ValidationException.class,
                    () -> borrowings.borrowBook(admin, nimal.getId(), bookId, invalid));
            assertEquals(Set.of("dueDate"), error.getErrors().keySet());
        }
        assertEquals(latest,
                borrowings.borrowBook(admin, nimal.getId(), bookId, latest).getDueDate());
    }

    @Test
    void overdueLoansAreIdentified() {
        borrowings.borrowBook(nimal, nimal.getId(), bookId);
        portal.clock.advance(Duration.ofDays(14));
        assertEquals(List.of(), borrowings.getOverdueBorrowings(admin));

        portal.clock.advance(Duration.ofDays(1));
        BorrowingBean overdue = borrowings.getOverdueBorrowings(admin).get(0);
        assertEquals("OVERDUE", overdue.getStatus());
        assertEquals(new BigDecimal("10.00"), overdue.getFineAmount());

        assertEquals(1, borrowings.markOverdueBorrowings());
        assertEquals(0, borrowings.markOverdueBorrowings());
        assertEquals("RETURNED", borrowings.returnBook(admin, overdue.getId()).getStatus());
    }

    @Test
    void bookCanBeDeletedOnlyWithoutActiveRecords() {
        BookService books = portal.services.books();
        int loan = borrowings.borrowBook(nimal, nimal.getId(), bookId).getId();
        assertThrows(BusinessRuleException.class, () -> books.deleteBook(admin, bookId));

        borrowings.returnBook(admin, loan);
        int reservation = reservations.reserve(amara, bookId).getId();
        assertThrows(BusinessRuleException.class, () -> books.deleteBook(admin, bookId));

        reservations.cancel(admin, reservation);
        books.deleteBook(admin, bookId);
        assertThrows(NotFoundException.class, () -> books.getBook(bookId));
    }

    @Test
    void lastCopyIsLentOnlyOnceToSimultaneousBorrowers() throws Exception {
        assertEquals(1, countSuccesses(List.of(
                () -> borrowings.borrowBook(nimal, nimal.getId(), bookId),
                () -> borrowings.borrowBook(amara, amara.getId(), bookId))));
        assertEquals(0, portal.availableCopies(bookId));
    }

    @Test
    void simultaneousReservationsCreateNoDuplicate() throws Exception {
        assertEquals(1, countSuccesses(List.of(
                () -> reservations.reserve(nimal, bookId),
                () -> reservations.reserve(nimal, bookId),
                () -> reservations.reserve(nimal, bookId))));
    }

    /** Runs the tasks at the same time; those that fail must fail with a business rule. */
    private static int countSuccesses(List<Callable<Object>> tasks) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        try {
            int successes = 0;
            for (Future<Object> result : executor.invokeAll(tasks)) {
                try {
                    result.get();
                    successes++;
                } catch (ExecutionException e) {
                    assertEquals(BusinessRuleException.class, e.getCause().getClass());
                }
            }
            return successes;
        } finally {
            executor.shutdownNow();
        }
    }
}
