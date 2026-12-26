package com.bookverse.repository.jdbc;

import com.bookverse.beans.BorrowingBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.model.BorrowingStatus;
import com.bookverse.repository.BorrowingRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Stores loans in the {@code borrowings} table. */
public final class JdbcBorrowingRepository implements BorrowingRepository {

    private static final String SELECT = """
            SELECT id, member_id, book_id, borrow_date, due_date, return_date, status, fine_amount
            FROM borrowings
            """;
    private static final String NEWEST_FIRST = "ORDER BY borrow_date DESC, id DESC";

    private final JdbcExecutor jdbc;

    public JdbcBorrowingRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<BorrowingBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE id = ?", JdbcBorrowingRepository::map, id);
    }

    @Override
    public List<BorrowingBean> findAll() {
        return jdbc.query(SELECT + NEWEST_FIRST, JdbcBorrowingRepository::map);
    }

    @Override
    public List<BorrowingBean> findBorrowingsByMember(int memberId) {
        return jdbc.query(SELECT + "WHERE member_id = ? " + NEWEST_FIRST,
                JdbcBorrowingRepository::map, memberId);
    }

    @Override
    public List<BorrowingBean> findOverdue(LocalDate today) {
        // Goes by the date, because the stored status may not have been refreshed yet
        return jdbc.query(SELECT + "WHERE return_date IS NULL AND due_date < ? ORDER BY due_date, id",
                JdbcBorrowingRepository::map, today);
    }

    @Override
    public int markOverdue(LocalDate today) {
        return jdbc.update("""
                UPDATE borrowings SET status = ?, updated_at = CURRENT_TIMESTAMP
                WHERE status = ? AND due_date < ?
                """, BorrowingStatus.OVERDUE.name(), BorrowingStatus.BORROWED.name(), today);
    }

    @Override
    public boolean hasActiveForBook(int bookId) {
        return jdbc.queryOne(
                "SELECT 1 FROM borrowings WHERE book_id = ? AND return_date IS NULL LIMIT 1",
                row -> true, bookId).isPresent();
    }

    @Override
    public void save(BorrowingBean borrowing) {
        borrowing.setId(jdbc.insert("""
                INSERT INTO borrowings (member_id, book_id, borrow_date, due_date, return_date,
                                        status, fine_amount)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                borrowing.getMemberId(), borrowing.getBookId(), borrowing.getBorrowDate(),
                borrowing.getDueDate(), borrowing.getReturnDate(), borrowing.getStatus(),
                borrowing.getFineAmount()));
    }

    @Override
    public boolean update(BorrowingBean borrowing) {
        return jdbc.update("""
                UPDATE borrowings
                SET member_id = ?, book_id = ?, borrow_date = ?, due_date = ?, return_date = ?,
                    status = ?, fine_amount = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                borrowing.getMemberId(), borrowing.getBookId(), borrowing.getBorrowDate(),
                borrowing.getDueDate(), borrowing.getReturnDate(), borrowing.getStatus(),
                borrowing.getFineAmount(), borrowing.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM borrowings WHERE id = ?", id) > 0;
    }

    @Override
    public int deleteByBook(int bookId) {
        return jdbc.update("DELETE FROM borrowings WHERE book_id = ?", bookId);
    }

    private static BorrowingBean map(ResultSet row) throws SQLException {
        BorrowingBean borrowing = new BorrowingBean();
        borrowing.setId(row.getInt("id"));
        borrowing.setMemberId(row.getInt("member_id"));
        borrowing.setBookId(row.getInt("book_id"));
        borrowing.setBorrowDate(row.getObject("borrow_date", LocalDate.class));
        borrowing.setDueDate(row.getObject("due_date", LocalDate.class));
        borrowing.setReturnDate(row.getObject("return_date", LocalDate.class));
        borrowing.setStatus(row.getString("status"));
        borrowing.setFineAmount(row.getBigDecimal("fine_amount"));
        return borrowing;
    }
}
