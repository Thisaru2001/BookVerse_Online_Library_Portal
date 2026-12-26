package com.bookverse.model;

/** Kind of event in the list of recent library activities. */
public enum ActivityType {
    /** A member created an account. */
    REGISTERED,
    /** A member reserved a book. */
    RESERVED,
    /** A book was lent to a member. */
    BORROWED,
    /** A member brought a book back. */
    RETURNED
}
