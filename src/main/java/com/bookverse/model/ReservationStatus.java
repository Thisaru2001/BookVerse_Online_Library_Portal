package com.bookverse.model;

/** Stage of a book reservation. */
public enum ReservationStatus {
    /** Waiting for a decision by the library. */
    PENDING,
    /** A copy of the book is held for the member. */
    APPROVED,
    /** Withdrawn by the member or declined by the library. */
    CANCELLED,
    /** No longer in force: not collected in time, or completed because the book was borrowed. */
    EXPIRED;

    /** Tells whether a reservation in this status is still in force. */
    public boolean isActive() {
        return this == PENDING || this == APPROVED;
    }

    /** Active reservations may be closed, and pending ones approved; closed ones are final. */
    public boolean canChangeTo(ReservationStatus next) {
        return switch (next) {
            case PENDING -> false;
            case APPROVED -> this == PENDING;
            case CANCELLED, EXPIRED -> isActive();
        };
    }
}
