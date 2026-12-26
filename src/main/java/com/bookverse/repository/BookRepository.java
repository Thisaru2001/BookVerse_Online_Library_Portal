package com.bookverse.repository;

import com.bookverse.beans.BookBean;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Stores books. */
public interface BookRepository extends CrudRepository<BookBean> {

    Optional<BookBean> findByIsbn(String isbn);

    /**
     * Finds books whose title, author, ISBN or category contains the keyword, ignoring case.
     *
     * @param keyword       the text to look for; empty for any book
     * @param category      the exact name of a category; empty for all categories
     * @param availableOnly whether to leave out books without an available copy
     * @param limit         the greatest number of books to return
     * @param offset        the number of books to skip
     */
    List<BookBean> searchBooks(String keyword, String category, boolean availableOnly,
                               int limit, int offset);

    /** Counts the books that {@link #searchBooks} would find without a limit. */
    int countBooks(String keyword, String category, boolean availableOnly);

    /** Returns the most borrowed books; among equals, the newest additions come first. */
    List<BookBean> findPopular(int limit);

    List<BookBean> findAvailableBooks();

    List<BookBean> findByIds(Collection<Integer> ids);

    /**
     * Reads a book and locks it until the current transaction ends. Operations that change
     * loans or reservations of a book start with this, so they cannot interleave.
     */
    Optional<BookBean> findByIdForUpdate(int id);

    /** Adds to the available copies; returns false if the result would be out of range. */
    boolean changeAvailableCopies(int id, int difference);
}
