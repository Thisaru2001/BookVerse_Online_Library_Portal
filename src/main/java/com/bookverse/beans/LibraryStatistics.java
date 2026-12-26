package com.bookverse.beans;

import java.io.Serializable;

/** Figures of the library, counted in the database. */
public class LibraryStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private int books;
    private int copies;
    private int availableCopies;
    private int categories;
    private int members;
    private int activeReservations;
    private int currentBorrowings;
    private int overdueBorrowings;

    public LibraryStatistics() {
        // Required by the JavaBeans specification
    }

    public int getBooks() {
        return books;
    }

    public void setBooks(int books) {
        this.books = books;
    }

    public int getCopies() {
        return copies;
    }

    public void setCopies(int copies) {
        this.copies = copies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public int getCategories() {
        return categories;
    }

    public void setCategories(int categories) {
        this.categories = categories;
    }

    public int getMembers() {
        return members;
    }

    public void setMembers(int members) {
        this.members = members;
    }

    public int getActiveReservations() {
        return activeReservations;
    }

    public void setActiveReservations(int activeReservations) {
        this.activeReservations = activeReservations;
    }

    public int getCurrentBorrowings() {
        return currentBorrowings;
    }

    public void setCurrentBorrowings(int currentBorrowings) {
        this.currentBorrowings = currentBorrowings;
    }

    public int getOverdueBorrowings() {
        return overdueBorrowings;
    }

    public void setOverdueBorrowings(int overdueBorrowings) {
        this.overdueBorrowings = overdueBorrowings;
    }
}
