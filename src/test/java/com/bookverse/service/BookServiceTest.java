package com.bookverse.service;

import com.bookverse.TestPortal;
import com.bookverse.beans.AnnouncementBean;
import com.bookverse.beans.BookBean;
import com.bookverse.beans.BookPage;
import com.bookverse.beans.CategoryBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Covers what administrators manage: books, categories and announcements. */
class BookServiceTest {

    private static final String ISBN = "978-0-306-40615-7";

    private TestPortal portal;
    private BookService books;
    private MemberBean admin;

    @BeforeEach
    void open() {
        portal = new TestPortal();
        books = portal.services.books();
        admin = portal.admin();
    }

    @AfterEach
    void close() {
        portal.close();
    }

    private static List<String> titles(List<BookBean> found) {
        return found.stream().map(BookBean::getTitle).toList();
    }

    @Test
    void administratorCreatesReadsUpdatesAndDeletesBooks() {
        BookBean book = portal.addBook(ISBN, 3);
        assertEquals("9780306406157", book.getIsbn());
        assertEquals(3, book.getAvailableCopies());
        assertTrue(book.isAvailable());

        book.setTitle("Changed");
        book.setCategory("History");
        books.updateBook(admin, book);
        assertEquals("Changed", books.getBook(book.getId()).getTitle());
        assertEquals("History", books.getBook(book.getId()).getCategory());

        books.deleteBook(admin, book.getId());
        assertThrows(NotFoundException.class, () -> books.getBook(book.getId()));
        assertThrows(NotFoundException.class, () -> books.updateBook(admin, book));
        assertThrows(NotFoundException.class, () -> books.deleteBook(admin, book.getId()));
    }

    @Test
    void onlyAdministratorsManageBooks() {
        MemberBean nimal = portal.nimal();
        BookBean book = books.getBook(1);

        assertThrows(AccessDeniedException.class, () -> books.addBook(nimal, book));
        assertThrows(AccessDeniedException.class, () -> books.updateBook(nimal, book));
        assertThrows(AccessDeniedException.class, () -> books.deleteBook(nimal, 1));
        assertThrows(AccessDeniedException.class, () -> books.deleteBook(null, 1));
        // A manipulated bean does not help, because the stored role counts
        nimal.setRole("ADMIN");
        assertThrows(AccessDeniedException.class, () -> books.deleteBook(nimal, 1));
    }

    @Test
    void rejectsDuplicateIsbnInAnyNotation() {
        portal.addBook(ISBN, 1);

        assertThrows(BusinessRuleException.class, () -> portal.addBook("9780306406157", 1));
    }

    @Test
    void rejectsInvalidBookAndUnknownCategory() {
        ValidationException empty = assertThrows(ValidationException.class,
                () -> books.addBook(admin, new BookBean()));
        assertTrue(empty.getErrors().keySet().containsAll(Set.of("isbn", "title", "author")));

        BookBean book = books.getBook(1);
        book.setCategory("Unknown");
        ValidationException unknown = assertThrows(ValidationException.class,
                () -> books.updateBook(admin, book));
        assertEquals(Set.of("category"), unknown.getErrors().keySet());
    }

    @Test
    void changingTheTotalKeepsLentCopiesLent() {
        BookBean book = portal.addBook(ISBN, 3);
        portal.services.borrowings().borrowBook(admin, portal.nimal().getId(), book.getId());
        portal.services.borrowings().borrowBook(admin, portal.amara().getId(), book.getId());

        book.setTotalCopies(5); // This bean still says that 3 copies are available
        assertEquals(3, books.updateBook(admin, book).getAvailableCopies());
        book.setTotalCopies(2);
        assertFalse(books.updateBook(admin, book).isAvailable());
        book.setTotalCopies(1);
        assertThrows(ValidationException.class, () -> books.updateBook(admin, book));
    }

    @Test
    void searchesTitleAuthorCategoryAndIsbn() {
        assertEquals(List.of("Effective Java", "Java Concurrency in Practice"),
                titles(books.searchBooks("  JAVA ")));
        assertEquals(List.of("1984"), titles(books.searchBooks("orwell")));
        assertEquals(List.of("The Hobbit"), titles(books.searchBooks("fantasy")));
        assertEquals(List.of("Cosmos"), titles(books.searchBooks("978-0-345-53943-4")));
        assertEquals(18, books.searchBooks(" ").size());
        assertEquals(18, books.searchBooks(null).size());
    }

    @Test
    void pagesThroughTheCatalogue() {
        BookPage first = books.searchPage(null, null, false, 1);
        BookPage second = books.searchPage(null, null, false, 2);

        assertEquals(18, first.getTotalBooks());
        assertEquals(2, first.getTotalPages());
        assertEquals(12, first.getBooks().size());
        assertEquals(6, second.getBooks().size());
        List<BookBean> together = new ArrayList<>(first.getBooks());
        together.addAll(second.getBooks());
        assertEquals(books.getAllBooks(), together);

        assertEquals(1, books.searchPage(null, null, false, -5).getPage());
        assertEquals(2, books.searchPage(null, null, false, 99).getPage());
        BookPage empty = books.searchPage("no such book", null, false, 1);
        assertEquals(0, empty.getTotalBooks());
        assertEquals(1, empty.getTotalPages());
        assertEquals(4, books.searchPage(null, "Fiction", false, 1).getTotalBooks());
    }

    @Test
    void mostBorrowedBooksAreFeaturedFirst() {
        portal.services.borrowings().borrowBook(admin, portal.nimal().getId(), 1);
        portal.services.borrowings().borrowBook(admin, portal.amara().getId(), 1);
        portal.services.borrowings().borrowBook(admin, portal.nimal().getId(), 2);

        assertEquals(List.of(1, 2, 18, 17),
                books.getFeaturedBooks().stream().map(BookBean::getId).toList());
    }

    @Test
    void searchTreatsSpecialCharactersAsText() {
        for (String keyword : List.of("%", "_", "!", "' OR '1'='1", "'; DROP TABLE books; --")) {
            assertEquals(List.of(), books.searchBooks(keyword), keyword);
        }
        assertEquals(18, books.getAllBooks().size());
    }

    @Test
    void availableSearchLeavesOutLentBooks() {
        BookBean gatsby = books.searchBooks("gatsby").get(0); // The library has one copy
        portal.services.borrowings().borrowBook(admin, portal.nimal().getId(), gatsby.getId());

        assertEquals(1, books.searchBooks("gatsby").size());
        assertEquals(0, books.searchAvailableBooks("gatsby").size());
        assertEquals(17, books.getAvailableBooks().size());
        assertEquals(17, books.searchAvailableBooks("").size());
    }

    @Test
    void categoriesAreUniqueAndDeletedOnlyWhenEmpty() {
        CategoryService categories = portal.services.categories();
        CategoryBean poetry = new CategoryBean();
        poetry.setName("Poetry");
        categories.addCategory(admin, poetry);

        CategoryBean duplicate = new CategoryBean();
        duplicate.setName("Poetry");
        assertThrows(BusinessRuleException.class, () -> categories.addCategory(admin, duplicate));
        assertThrows(AccessDeniedException.class,
                () -> categories.deleteCategory(portal.nimal(), poetry.getId()));

        categories.deleteCategory(admin, poetry.getId());
        assertThrows(NotFoundException.class, () -> categories.getCategory(poetry.getId()));
        int science = categories.getAllCategories().stream()
                .filter(category -> category.getName().equals("Science"))
                .findFirst().orElseThrow().getId();
        assertThrows(BusinessRuleException.class, () -> categories.deleteCategory(admin, science));
    }

    @Test
    void announcementIsPublishedWhenActivated() {
        AnnouncementService announcements = portal.services.announcements();
        AnnouncementBean draft = new AnnouncementBean();
        draft.setTitle("Closed on Monday");
        draft.setContent("The library is closed.");
        announcements.addAnnouncement(admin, draft);
        assertNull(announcements.getAnnouncement(admin, draft.getId()).getPublishedAt());
        assertEquals(3, announcements.getActiveAnnouncements().size());

        draft.setActive(true);
        announcements.updateAnnouncement(admin, draft);
        assertNotNull(announcements.getAnnouncement(admin, draft.getId()).getPublishedAt());
        assertEquals(4, announcements.getActiveAnnouncements().size());

        assertThrows(AccessDeniedException.class,
                () -> announcements.deleteAnnouncement(portal.nimal(), draft.getId()));
        announcements.deleteAnnouncement(admin, draft.getId());
        assertEquals(3, announcements.getActiveAnnouncements().size());
    }
}
