package com.bookverse.model;

/** Stage of a loan. */
public enum BorrowingStatus {
    /** The member has the book and the due date has not passed. */
    BORROWED,
    /** The member has brought the book back. */
    RETURNED,
    /** The member still has the book after the due date. */
    OVERDUE
}
