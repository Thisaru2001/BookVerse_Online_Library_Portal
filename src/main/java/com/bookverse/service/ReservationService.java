package com.bookverse.service;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import com.bookverse.dao.TransactionManager;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.model.ReservationStatus;
import com.bookverse.repository.BookRepository;
import com.bookverse.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Reservations. Approving one takes a copy out of the available copies and holds it for the
 * member; cancelling or expiring an approved reservation gives the copy back.
 */
public final class ReservationService {

    private static final Logger LOG = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservations;
    private final BookRepository books;
    private final AccessControl access;
    private final TransactionManager transactions;
    private final Clock clock;
    private final int holdDays;

    ReservationService(ReservationRepository reservations, BookRepository books,
                       AccessControl access, TransactionManager transactions, Clock clock,
                       int holdDays) {
        this.reservations = reservations;
        this.books = books;
        this.access = access;
        this.transactions = transactions;
        this.clock = clock;
        this.holdDays = holdDays;
    }

    /** Creates a pending reservation for the acting member. */
    public ReservationBean reserve(MemberBean actor, int bookId) {
        int memberId = access.requireMember(actor).getId();
        return transactions.inTransaction(() -> {
            // The lock makes two simultaneous requests wait for each other, so that the
            // second one sees the reservation made by the first
            BookBean book = books.findByIdForUpdate(bookId)
                    .orElseThrow(() -> new NotFoundException("Book not found"));
            if (reservations.findActive(memberId, bookId).isPresent()) {
                throw new BusinessRuleException("You already have a reservation for this book");
            }
            if (!book.isAvailable()) {
                throw new BusinessRuleException("This book is currently not available");
            }
            ReservationBean reservation = new ReservationBean();
            reservation.setMemberId(memberId);
            reservation.setBookId(bookId);
            reservation.setReservationDate(now());
            reservations.save(reservation);
            LOG.info("Reservation {} created", reservation.getId());
            return reservation;
        });
    }

    /** Holds a copy for the member, for a limited number of days. */
    public ReservationBean approve(MemberBean actor, int reservationId) {
        access.requireAdmin(actor);
        return changeStatus(reservationId, ReservationStatus.APPROVED);
    }

    /** Withdraws a reservation; administrators use this to decline one. */
    public ReservationBean cancel(MemberBean actor, int reservationId) {
        access.requireSelfOrAdmin(actor, find(reservationId).getMemberId());
        return changeStatus(reservationId, ReservationStatus.CANCELLED);
    }

    public List<ReservationBean> getReservationsByMember(MemberBean actor, int memberId) {
        access.requireSelfOrAdmin(actor, memberId);
        return reservations.findReservationsByMember(memberId);
    }

    /** Returns the member's reservations that are pending or approved. */
    public List<ReservationBean> getActiveReservations(MemberBean actor, int memberId) {
        return getReservationsByMember(actor, memberId).stream()
                .filter(reservation ->
                        ReservationStatus.valueOf(reservation.getStatus()).isActive())
                .toList();
    }

    public List<ReservationBean> getAllReservations(MemberBean actor) {
        access.requireAdmin(actor);
        return reservations.findAll();
    }

    /** Finds the acting member's pending or approved reservation of a book. */
    public Optional<ReservationBean> findActiveReservation(MemberBean actor, int bookId) {
        return reservations.findActive(access.requireMember(actor).getId(), bookId);
    }

    /** Returns the reservations that wait for a decision. */
    public List<ReservationBean> getPendingReservations(MemberBean actor) {
        return getAllReservations(actor).stream()
                .filter(reservation ->
                        ReservationStatus.PENDING.name().equals(reservation.getStatus()))
                .toList();
    }

    /** Expires reservations that were not collected in time. Called regularly by the system. */
    public int expireLapsedReservations() {
        List<ReservationBean> lapsed = reservations.findLapsed(now());
        int expired = 0;
        for (ReservationBean reservation : lapsed) {
            try {
                changeStatus(reservation.getId(), ReservationStatus.EXPIRED);
                expired++;
            } catch (BusinessRuleException e) {
                LOG.debug("Reservation {} was closed in the meantime", reservation.getId());
            }
        }
        return expired;
    }

    private ReservationBean changeStatus(int id, ReservationStatus next) {
        return transactions.inTransaction(() -> {
            int bookId = find(id).getBookId();
            books.findByIdForUpdate(bookId);
            ReservationBean reservation = find(id); // Read again, now protected by the lock
            ReservationStatus current = ReservationStatus.valueOf(reservation.getStatus());
            if (!current.canChangeTo(next)) {
                throw new BusinessRuleException(
                        "A reservation cannot change from " + current + " to " + next);
            }
            if (next == ReservationStatus.APPROVED) {
                if (!books.changeAvailableCopies(bookId, -1)) {
                    throw new BusinessRuleException("No copy of this book is available");
                }
                reservation.setExpiryDate(now().plusDays(holdDays));
            } else if (current == ReservationStatus.APPROVED
                    && !books.changeAvailableCopies(bookId, 1)) {
                throw new IllegalStateException("Copy count of book " + bookId + " is wrong");
            }
            reservation.setStatus(next.name());
            reservations.update(reservation);
            LOG.info("Reservation {} changed from {} to {}", id, current, next);
            return reservation;
        });
    }

    private ReservationBean find(int id) {
        return reservations.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }
}
