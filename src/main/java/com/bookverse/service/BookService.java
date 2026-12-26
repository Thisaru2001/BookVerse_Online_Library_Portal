package com.bookverse.service;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.BookPage;
import com.bookverse.beans.MemberBean;
import com.bookverse.dao.TransactionManager;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.DuplicateKeyException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import com.bookverse.repository.BookRepository;
import com.bookverse.repository.BorrowingRepository;
import com.bookverse.repository.CategoryRepository;
import com.bookverse.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** The catalogue: searchable by everyone, managed by administrators. */
public final class BookService {

    private static final Logger LOG = LoggerFactory.getLogger(BookService.class);
    private static final int PAGE_SIZE = 12;
    private static final int FEATURED_BOOKS = 4;

    private final BookRepository books;
    private final CategoryRepository categories;
    private final ReservationRepository reservations;
    private final BorrowingRepository borrowings;
    private final AccessControl access;
    private final TransactionManager transactions;

    BookService(BookRepository books, CategoryRepository categories,
                ReservationRepository reservations, BorrowingRepository borrowings,
                AccessControl access, TransactionManager transactions) {
        this.books = books;
        this.categories = categories;
        this.reservations = reservations;
        this.borrowings = borrowings;
        this.access = access;
        this.transactions = transactions;
    }

    public List<BookBean> getAllBooks() {
        return books.findAll();
    }

    public List<BookBean> getAvailableBooks() {
        return books.findAvailableBooks();
    }

    public BookBean getBook(int id) {
        return books.findById(id).orElseThrow(BookService::notFound);
    }

    /** Returns the books with these ids by id, to show titles next to loans or reservations. */
    public Map<Integer, BookBean> getBooksById(Collection<Integer> ids) {
        return books.findByIds(Set.copyOf(ids)).stream()
                .collect(Collectors.toMap(BookBean::getId, Function.identity()));
    }

    /** Searches title, author, ISBN and category; a blank keyword returns every book. */
    public List<BookBean> searchBooks(String keyword) {
        return searchBooks(keyword, null, false);
    }

    /** Like {@link #searchBooks(String)}, limited to books that can be borrowed now. */
    public List<BookBean> searchAvailableBooks(String keyword) {
        return searchBooks(keyword, null, true);
    }

    /** Searches by keyword within one category; blank or null means no restriction. */
    public List<BookBean> searchBooks(String keyword, String category, boolean availableOnly) {
        return books.searchBooks(orEmpty(keyword), orEmpty(category), availableOnly,
                Integer.MAX_VALUE, 0);
    }

    /** Returns one page of a search. A page number that is out of range gives the nearest page. */
    public BookPage searchPage(String keyword, String category, boolean availableOnly, int page) {
        String text = orEmpty(keyword);
        String name = orEmpty(category);
        int totalBooks = books.countBooks(text, name, availableOnly);
        int totalPages = Math.max(1, (totalBooks + PAGE_SIZE - 1) / PAGE_SIZE);
        int current = Math.max(1, Math.min(page, totalPages));

        BookPage result = new BookPage();
        result.setBooks(new ArrayList<>(books.searchBooks(text, name, availableOnly,
                PAGE_SIZE, (current - 1) * PAGE_SIZE)));
        result.setPage(current);
        result.setTotalPages(totalPages);
        result.setTotalBooks(totalBooks);
        return result;
    }

    /** Returns the most borrowed books, filled up with the newest ones. */
    public List<BookBean> getFeaturedBooks() {
        return books.findPopular(FEATURED_BOOKS);
    }

    /** Adds a book, of which all copies are available at first. */
    public BookBean addBook(MemberBean actor, BookBean book) {
        access.requireAdmin(actor);
        setAvailableCopies(book, book.getTotalCopies());
        validate(book);
        withUniqueIsbn(() -> books.save(book));
        LOG.info("Book {} added by {}", book.getId(), actor.getId());
        return getBook(book.getId());
    }

    /**
     * Changes a book. The available copies follow from the new total; the value in the given
     * bean is ignored, because loans may have changed it since the bean was read.
     */
    public BookBean updateBook(MemberBean actor, BookBean book) {
        access.requireAdmin(actor);
        withUniqueIsbn(() -> transactions.runInTransaction(() -> {
            BookBean stored = lock(book.getId());
            int copiesInUse = stored.getTotalCopies() - stored.getAvailableCopies();
            if (book.getTotalCopies() < copiesInUse) {
                throw new ValidationException(Map.of("totalCopies",
                        "must be at least " + copiesInUse + ", the copies on loan or held"));
            }
            setAvailableCopies(book, book.getTotalCopies() - copiesInUse);
            validate(book);
            books.update(book);
        }));
        LOG.info("Book {} updated by {}", book.getId(), actor.getId());
        return getBook(book.getId());
    }

    /** Deletes a book with its closed loans and reservations, unless any is still active. */
    public void deleteBook(MemberBean actor, int id) {
        access.requireAdmin(actor);
        transactions.runInTransaction(() -> {
            lock(id);
            if (borrowings.hasActiveForBook(id)) {
                throw new BusinessRuleException("This book is on loan and cannot be deleted");
            }
            if (reservations.hasActiveForBook(id)) {
                throw new BusinessRuleException("This book is reserved and cannot be deleted");
            }
            borrowings.deleteByBook(id);
            reservations.deleteByBook(id);
            books.delete(id);
        });
        LOG.info("Book {} deleted by {}", id, actor.getId());
    }

    private BookBean lock(int id) {
        return books.findByIdForUpdate(id).orElseThrow(BookService::notFound);
    }

    private void validate(BookBean book) {
        Map<String, String> errors = new LinkedHashMap<>(book.validate());
        if (!errors.containsKey("category")
                && categories.findByName(book.getCategory()).isEmpty()) {
            errors.put("category", "does not exist");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static void setAvailableCopies(BookBean book, int copies) {
        book.setAvailableCopies(copies);
        book.setAvailable(copies > 0);
    }

    private static void withUniqueIsbn(Runnable operation) {
        try {
            operation.run();
        } catch (DuplicateKeyException e) {
            throw new BusinessRuleException("A book with this ISBN already exists");
        }
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text.strip();
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Book not found");
    }
}
