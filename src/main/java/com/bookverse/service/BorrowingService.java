package com.bookverse.service;

import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import com.bookverse.dao.TransactionManager;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.ConfigurationException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import com.bookverse.model.BorrowingStatus;
import com.bookverse.model.ReservationStatus;
import com.bookverse.model.UserRole;
import com.bookverse.repository.BookRepository;
import com.bookverse.repository.BorrowingRepository;
import com.bookverse.repository.MemberRepository;
import com.bookverse.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Loans, returns and overdue fines. */
public final class BorrowingService {

    private static final Logger LOG = LoggerFactory.getLogger(BorrowingService.class);

    private final BorrowingRepository borrowings;
    private final BookRepository books;
    private final ReservationRepository reservations;
    private final MemberRepository members;
    private final AccessControl access;
    private final TransactionManager transactions;
    private final Clock clock;
    private final int loanDays;
    private final int maxLoanDays;
    private final BigDecimal dailyFine;

    BorrowingService(BorrowingRepository borrowings, BookRepository books,
                     ReservationRepository reservations, MemberRepository members,
                     AccessControl access, TransactionManager transactions, Clock clock,
                     int loanDays, int maxLoanDays, BigDecimal dailyFine) {
        if (loanDays < 1 || maxLoanDays < loanDays) {
            throw new ConfigurationException("library.loan.days must be at least 1 and not"
                    + " more than library.loan.maxDays");
        }
        this.borrowings = borrowings;
        this.books = books;
        this.reservations = reservations;
        this.members = members;
        this.access = access;
        this.transactions = transactions;
        this.clock = clock;
        this.loanDays = loanDays;
        this.maxLoanDays = maxLoanDays;
        this.dailyFine = dailyFine;
    }

    /** Returns the due date of a loan that starts today and has the usual length. */
    public LocalDate usualDueDate() {
        return today().plusDays(loanDays);
    }

    /** Returns the first permitted due date, tomorrow. */
    public LocalDate earliestDueDate() {
        return today().plusDays(1);
    }

    /** Returns the last due date that library.loan.maxDays permits for a loan from today. */
    public LocalDate latestDueDate() {
        return today().plusDays(maxLoanDays);
    }

    /** Lends a copy until the usual due date. */
    public BorrowingBean borrowBook(MemberBean actor, int memberId, int bookId) {
        return borrowBook(actor, memberId, bookId, usualDueDate());
    }

    /**
     * Lends a copy to a member. A copy held for the member's approved reservation is used if
     * there is one. Any active reservation of the member for this book is fulfilled.
     */
    public BorrowingBean borrowBook(MemberBean actor, int memberId, int bookId,
                                    LocalDate dueDate) {
        access.requireSelfOrAdmin(actor, memberId);
        if (dueDate.isBefore(earliestDueDate()) || dueDate.isAfter(latestDueDate())) {
            throw new ValidationException(Map.of("dueDate",
                    "must be between tomorrow and " + latestDueDate()));
        }
        return transactions.inTransaction(() -> {
            members.findById(memberId).filter(MemberBean::isActive)
                    .filter(member -> UserRole.MEMBER.name().equals(member.getRole()))
                    .orElseThrow(() -> new BusinessRuleException(
                            "Books are lent only to members with an active account"));
            books.findByIdForUpdate(bookId)
                    .orElseThrow(() -> new NotFoundException("Book not found"));

            Optional<ReservationBean> reservation = reservations.findActive(memberId, bookId);
            boolean copyIsHeld = reservation
                    .map(ReservationBean::getStatus)
                    .filter(ReservationStatus.APPROVED.name()::equals)
                    .isPresent();
            if (!copyIsHeld && !books.changeAvailableCopies(bookId, -1)) {
                throw new BusinessRuleException("This book is currently not available");
            }
            reservation.ifPresent(collected -> {
                collected.setStatus(ReservationStatus.FULFILLED.name());
                reservations.update(collected);
                LOG.info("Reservation {} fulfilled", collected.getId());
            });

            BorrowingBean borrowing = new BorrowingBean();
            borrowing.setMemberId(memberId);
            borrowing.setBookId(bookId);
            borrowing.setBorrowDate(today());
            borrowing.setDueDate(dueDate);
            borrowings.save(borrowing);
            LOG.info("Borrowing {} created", borrowing.getId());
            return borrowing;
        });
    }

    /** Records the return of a book, fixes the fine and makes the copy available again. */
    public BorrowingBean returnBook(MemberBean actor, int borrowingId) {
        access.requireAdmin(actor);
        return transactions.inTransaction(() -> {
            int bookId = find(borrowingId).getBookId();
            books.findByIdForUpdate(bookId);
            BorrowingBean borrowing = find(borrowingId); // Read again, now protected by the lock
            if (borrowing.getReturnDate() != null) {
                throw new BusinessRuleException("This book has already been returned");
            }
            borrowing.setReturnDate(today());
            borrowing.setStatus(BorrowingStatus.RETURNED.name());
            borrowing.setFineAmount(calculateFine(borrowing));
            borrowings.update(borrowing);
            if (!books.changeAvailableCopies(bookId, 1)) {
                throw new IllegalStateException("Copy count of book " + bookId + " is wrong");
            }
            LOG.info("Borrowing {} returned", borrowingId);
            return borrowing;
        });
    }

    /** Multiplies the days after the due date, until the return or today, by the daily rate. */
    public BigDecimal calculateFine(BorrowingBean borrowing) {
        LocalDate end = borrowing.getReturnDate() == null ? today() : borrowing.getReturnDate();
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(borrowing.getDueDate(), end));
        return dailyFine.multiply(BigDecimal.valueOf(daysLate)).setScale(2, RoundingMode.HALF_UP);
    }

    public List<BorrowingBean> getBorrowingsByMember(MemberBean actor, int memberId) {
        access.requireSelfOrAdmin(actor, memberId);
        return upToDate(borrowings.findBorrowingsByMember(memberId));
    }

    /** Returns the books the member has at the moment. */
    public List<BorrowingBean> getCurrentBorrowings(MemberBean actor, int memberId) {
        return getBorrowingsByMember(actor, memberId).stream()
                .filter(loan -> loan.getReturnDate() == null).toList();
    }

    /** Returns the loans the member has finished. */
    public List<BorrowingBean> getReadingHistory(MemberBean actor, int memberId) {
        return getBorrowingsByMember(actor, memberId).stream()
                .filter(loan -> loan.getReturnDate() != null).toList();
    }

    public List<BorrowingBean> getAllBorrowings(MemberBean actor) {
        access.requireAdmin(actor);
        return upToDate(borrowings.findAll());
    }

    public List<BorrowingBean> getOverdueBorrowings(MemberBean actor) {
        access.requireAdmin(actor);
        return upToDate(borrowings.findOverdue(today()));
    }

    /** Stores the OVERDUE status of late loans. Called regularly by the system. */
    public int markOverdueBorrowings() {
        return borrowings.markOverdue(today());
    }

    /** Shows today's status and fine of open loans; the fine is stored only on return. */
    private List<BorrowingBean> upToDate(List<BorrowingBean> loans) {
        for (BorrowingBean loan : loans) {
            if (loan.getReturnDate() == null && loan.getDueDate().isBefore(today())) {
                loan.setStatus(BorrowingStatus.OVERDUE.name());
                loan.setFineAmount(calculateFine(loan));
            }
        }
        return loans;
    }

    private BorrowingBean find(int id) {
        return borrowings.findById(id)
                .orElseThrow(() -> new NotFoundException("Borrowing not found"));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
