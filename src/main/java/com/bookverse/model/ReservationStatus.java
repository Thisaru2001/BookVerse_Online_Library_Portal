package com.bookverse.model;

/** Stage of a book reservation. */
public enum ReservationStatus {
    /** Waiting for a decision by the library. */
    PENDING,
    /** A copy of the book is held for the member. */
    APPROVED,
    /** Withdrawn by the member or declined by the library. */
    CANCELLED,
    /** Completed: the member collected the book. */
    FULFILLED,
    /** The approved book was not collected before the deadline. */
    EXPIRED;

    /** Tells whether a reservation in this status is still in force. */
    public boolean isActive() {
        return this == PENDING || this == APPROVED;
    }

    /**
     * Pending reservations may be approved, active ones cancelled or fulfilled, and only
     * approved ones have a deadline after which they expire. All other statuses are final.
     */
    public boolean canChangeTo(ReservationStatus next) {
        return switch (next) {
            case PENDING -> false;
            case APPROVED -> this == PENDING;
            case CANCELLED, FULFILLED -> isActive();
            case EXPIRED -> this == APPROVED;
        };
    }
}
