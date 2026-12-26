package com.bookverse.repository.jdbc;

import com.bookverse.beans.BookBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.repository.BookRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Stores books in the {@code books} table. The bean holds the category's name, the table its
 * id. ISBNs are kept without hyphens. {@code available} is derived from the available copies.
 */
public final class JdbcBookRepository implements BookRepository {

    private static final String SELECT = """
            SELECT b.id, b.isbn, b.title, b.author, b.publisher, b.description,
                   c.name AS category, b.publication_year, b.total_copies, b.available_copies,
                   b.cover_image
            FROM books b JOIN categories c ON c.id = b.category_id
            """;
    private static final String MATCHES = """
            WHERE (LOWER(b.title) LIKE ? ESCAPE '!' OR LOWER(b.author) LIKE ? ESCAPE '!'
             OR LOWER(c.name) LIKE ? ESCAPE '!' OR LOWER(b.isbn) LIKE ? ESCAPE '!')
            AND (? = '' OR c.name = ?) AND (? = FALSE OR b.available_copies > 0)
            """;
    private static final String ORDER = "ORDER BY b.title, b.id";

    private final JdbcExecutor jdbc;

    public JdbcBookRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<BookBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE b.id = ?", JdbcBookRepository::map, id);
    }

    @Override
    public Optional<BookBean> findByIsbn(String isbn) {
        return jdbc.queryOne(SELECT + "WHERE b.isbn = ?", JdbcBookRepository::map,
                normalizeIsbn(isbn));
    }

    @Override
    public List<BookBean> findAll() {
        return jdbc.query(SELECT + ORDER, JdbcBookRepository::map);
    }

    @Override
    public List<BookBean> findAvailableBooks() {
        return jdbc.query(SELECT + "WHERE b.available_copies > 0 " + ORDER, JdbcBookRepository::map);
    }

    @Override
    public List<BookBean> searchBooks(String keyword, String category, boolean availableOnly,
                                      int limit, int offset) {
        String text = containing(keyword);
        return jdbc.query(SELECT + MATCHES + ORDER + " LIMIT ? OFFSET ?",
                JdbcBookRepository::map,
                text, text, text, containing(keyword.replace("-", "")),
                category, category, availableOnly, limit, offset);
    }

    @Override
    public int countBooks(String keyword, String category, boolean availableOnly) {
        String text = containing(keyword);
        return jdbc.queryOne("SELECT COUNT(*) FROM books b JOIN categories c ON c.id = b.category_id "
                        + MATCHES, row -> row.getInt(1),
                text, text, text, containing(keyword.replace("-", "")),
                category, category, availableOnly).orElseThrow();
    }

    @Override
    public List<BookBean> findPopular(int limit) {
        return jdbc.query(SELECT + """
                ORDER BY (SELECT COUNT(*) FROM borrowings l WHERE l.book_id = b.id) DESC, b.id DESC
                LIMIT ?
                """, JdbcBookRepository::map, limit);
    }

    @Override
    public List<BookBean> findByIds(Collection<Integer> ids) {
        return ids.isEmpty() ? List.of() : jdbc.query(
                SELECT + "WHERE b.id IN (" + JdbcExecutor.placeholders(ids.size()) + ") " + ORDER,
                JdbcBookRepository::map, ids.toArray());
    }

    /** Builds a LIKE pattern in which %, _ and ! of the keyword have no special meaning. */
    private static String containing(String keyword) {
        String escaped = keyword.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    @Override
    public Optional<BookBean> findByIdForUpdate(int id) {
        // The lock is taken first; the read that follows then sees the latest data
        return jdbc.queryOne("SELECT id FROM books WHERE id = ? FOR UPDATE",
                row -> row.getInt("id"), id).flatMap(this::findById);
    }

    @Override
    public boolean changeAvailableCopies(int id, int difference) {
        return jdbc.update("""
                UPDATE books
                SET available_copies = available_copies + ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ? AND available_copies + ? BETWEEN 0 AND total_copies
                """, difference, id, difference) > 0;
    }

    @Override
    public void save(BookBean book) {
        book.setId(jdbc.insert("""
                INSERT INTO books (isbn, title, author, publisher, description, category_id,
                                   publication_year, total_copies, available_copies, cover_image)
                VALUES (?, ?, ?, ?, ?, (SELECT id FROM categories WHERE name = ?), ?, ?, ?, ?)
                """,
                normalizeIsbn(book.getIsbn()), book.getTitle(), book.getAuthor(),
                book.getPublisher(), book.getDescription(), book.getCategory(),
                book.getPublicationYear(), book.getTotalCopies(), book.getAvailableCopies(),
                book.getCoverImage()));
    }

    @Override
    public boolean update(BookBean book) {
        return jdbc.update("""
                UPDATE books
                SET isbn = ?, title = ?, author = ?, publisher = ?, description = ?,
                    category_id = (SELECT id FROM categories WHERE name = ?),
                    publication_year = ?, total_copies = ?, available_copies = ?,
                    cover_image = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                normalizeIsbn(book.getIsbn()), book.getTitle(), book.getAuthor(),
                book.getPublisher(), book.getDescription(), book.getCategory(),
                book.getPublicationYear(), book.getTotalCopies(), book.getAvailableCopies(),
                book.getCoverImage(), book.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM books WHERE id = ?", id) > 0;
    }

    private static String normalizeIsbn(String isbn) {
        return isbn == null ? null : isbn.replace("-", "").toUpperCase(Locale.ROOT);
    }

    private static BookBean map(ResultSet row) throws SQLException {
        BookBean book = new BookBean();
        book.setId(row.getInt("id"));
        book.setIsbn(row.getString("isbn"));
        book.setTitle(row.getString("title"));
        book.setAuthor(row.getString("author"));
        book.setPublisher(row.getString("publisher"));
        book.setDescription(row.getString("description"));
        book.setCategory(row.getString("category"));
        book.setPublicationYear(row.getInt("publication_year"));
        book.setTotalCopies(row.getInt("total_copies"));
        book.setAvailableCopies(row.getInt("available_copies"));
        book.setCoverImage(row.getString("cover_image"));
        book.setAvailable(book.getAvailableCopies() > 0);
        return book;
    }
}
