package com.bookverse.repository;

import com.bookverse.beans.BookBean;

import java.util.List;
import java.util.Optional;

/** Stores books. */
public interface BookRepository extends CrudRepository<BookBean> {

    Optional<BookBean> findByIsbn(String isbn);

    /** Finds books whose title, author, ISBN or category contains the keyword, ignoring case. */
    List<BookBean> searchBooks(String keyword);

    /** Like {@link #searchBooks}, limited to books with an available copy. */
    List<BookBean> searchAvailableBooks(String keyword);

    List<BookBean> findAvailableBooks();

    /**
     * Reads a book and locks it until the current transaction ends. Operations that change
     * loans or reservations of a book start with this, so they cannot interleave.
     */
    Optional<BookBean> findByIdForUpdate(int id);

    /** Adds to the available copies; returns false if the result would be out of range. */
    boolean changeAvailableCopies(int id, int difference);
}
