package com.bookverse.beans;

import com.bookverse.model.BorrowingStatus;
import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * The loan of one copy of a book to a member.
 */
public class BorrowingBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int memberId;
    private int bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
    private BigDecimal fineAmount;

    /** Creates an empty bean with status {@link BorrowingStatus#BORROWED} and no fine. */
    public BorrowingBean() {
        status = BorrowingStatus.BORROWED.name();
        fineAmount = BigDecimal.ZERO;
    }

    /** Returns the database id, or 0 if the loan is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the id of the {@link MemberBean} who borrowed the book. */
    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    /** Returns the id of the borrowed {@link BookBean}. */
    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    /** Returns the day the book was borrowed. */
    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    /** Returns the last day to return the book without a fine. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /** Returns the day the book was returned, or null while it is on loan. */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    /** Returns the name of a {@link BorrowingStatus}. */
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Returns the fine; a {@link BigDecimal}, because binary fractions distort money. */
    public BigDecimal getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(BigDecimal fineAmount) {
        this.fineAmount = fineAmount;
    }

    /**
     * Checks the references, the order of the dates, the status and the fine.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireId("memberId", memberId);
        errors.requireId("bookId", bookId);
        errors.requirePresent("borrowDate", borrowDate);
        errors.requirePresent("dueDate", dueDate);
        errors.check("dueDate", dueDate == null || borrowDate == null
                || !dueDate.isBefore(borrowDate), "must not be before the borrow date");
        errors.check("returnDate", returnDate == null || borrowDate == null
                || !returnDate.isBefore(borrowDate), "must not be before the borrow date");
        errors.requireConstant("status", status, BorrowingStatus.class);
        errors.check("returnDate",
                BorrowingStatus.RETURNED.name().equals(status) == (returnDate != null),
                "must be set exactly when the status is " + BorrowingStatus.RETURNED);
        errors.requirePresent("fineAmount", fineAmount);
        errors.check("fineAmount", fineAmount == null || fineAmount.signum() >= 0,
                "must not be negative");
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof BorrowingBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "BorrowingBean{id=" + id + ", memberId=" + memberId + ", bookId=" + bookId
                + ", borrowDate=" + borrowDate + ", dueDate=" + dueDate
                + ", returnDate=" + returnDate + ", status=" + status
                + ", fineAmount=" + fineAmount + '}';
    }
}
