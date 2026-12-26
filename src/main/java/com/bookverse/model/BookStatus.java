package com.bookverse.model;

/** Whether a book can be borrowed now. Derived from the copies, not stored. */
public enum BookStatus {

    AVAILABLE("Available"),
    UNAVAILABLE("Not available"),
    NO_COPIES("No copies in the library");

    private final String label;

    BookStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static BookStatus of(int totalCopies, boolean available) {
        if (available) {
            return AVAILABLE;
        }
        return totalCopies == 0 ? NO_COPIES : UNAVAILABLE;
    }
}
