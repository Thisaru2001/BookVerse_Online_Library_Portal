package com.bookverse.beans;

import com.bookverse.model.ReservationStatus;
import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * A member's request to have a book held for them.
 */
public class ReservationBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int memberId;
    private int bookId;
    private LocalDateTime reservationDate;
    private String status;
    private LocalDateTime expiryDate;

    /** Creates an empty bean with the initial status, {@link ReservationStatus#PENDING}. */
    public ReservationBean() {
        status = ReservationStatus.PENDING.name();
    }

    /** Returns the database id, or 0 if the reservation is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the id of the {@link MemberBean} who made the reservation. */
    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    /** Returns the id of the reserved {@link BookBean}. */
    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    /** Returns when the reservation was made. */
    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDateTime reservationDate) {
        this.reservationDate = reservationDate;
    }

    /** Returns the name of a {@link ReservationStatus}. */
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Returns when the reservation lapses, or null if that is not decided yet. */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Checks the references, the dates and the status.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireId("memberId", memberId);
        errors.requireId("bookId", bookId);
        errors.requirePresent("reservationDate", reservationDate);
        errors.requireConstant("status", status, ReservationStatus.class);
        errors.check("expiryDate", expiryDate == null || reservationDate == null
                || expiryDate.isAfter(reservationDate), "must be after the reservation date");
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof ReservationBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "ReservationBean{id=" + id + ", memberId=" + memberId + ", bookId=" + bookId
                + ", reservationDate=" + reservationDate + ", status=" + status
                + ", expiryDate=" + expiryDate + '}';
    }
}
