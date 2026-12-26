package com.bookverse.model;

/** Stage of a book reservation. */
public enum ReservationStatus {
    /** Waiting for a decision by the library. */
    PENDING,
    /** The book is held for the member. */
    APPROVED,
    /** Withdrawn by the member or declined by the library. */
    CANCELLED,
    /** Not collected in time. */
    EXPIRED
}
