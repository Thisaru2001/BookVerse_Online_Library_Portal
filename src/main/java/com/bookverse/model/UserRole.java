package com.bookverse.model;

/** Role of a portal user, which decides what the user may do. */
public enum UserRole {
    /** Browses, reserves and borrows books. */
    MEMBER,
    /** Manages books, members and announcements. */
    ADMIN
}
