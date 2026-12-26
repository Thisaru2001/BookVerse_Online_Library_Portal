package com.bookverse.repository.jdbc;

import com.bookverse.beans.ReservationBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.model.ReservationStatus;
import com.bookverse.repository.ReservationRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Stores reservations in the {@code reservations} table. */
public final class JdbcReservationRepository implements ReservationRepository {

    private static final String SELECT = """
            SELECT id, member_id, book_id, reservation_date, status, expiry_date
            FROM reservations
            """;
    private static final String NEWEST_FIRST = "ORDER BY reservation_date DESC, id DESC";
    private static final String PENDING = ReservationStatus.PENDING.name();
    private static final String APPROVED = ReservationStatus.APPROVED.name();

    private final JdbcExecutor jdbc;

    public JdbcReservationRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<ReservationBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE id = ?", JdbcReservationRepository::map, id);
    }

    @Override
    public List<ReservationBean> findAll() {
        return jdbc.query(SELECT + NEWEST_FIRST, JdbcReservationRepository::map);
    }

    @Override
    public List<ReservationBean> findReservationsByMember(int memberId) {
        return jdbc.query(SELECT + "WHERE member_id = ? " + NEWEST_FIRST,
                JdbcReservationRepository::map, memberId);
    }

    @Override
    public Optional<ReservationBean> findActive(int memberId, int bookId) {
        return jdbc.queryOne(SELECT + "WHERE member_id = ? AND book_id = ? AND status IN (?, ?)",
                JdbcReservationRepository::map, memberId, bookId, PENDING, APPROVED);
    }

    @Override
    public boolean hasActiveForBook(int bookId) {
        return jdbc.queryOne(
                "SELECT 1 FROM reservations WHERE book_id = ? AND status IN (?, ?) LIMIT 1",
                row -> true, bookId, PENDING, APPROVED).isPresent();
    }

    @Override
    public List<ReservationBean> findLapsed(LocalDateTime now) {
        return jdbc.query(SELECT + "WHERE status IN (?, ?) AND expiry_date < ? ORDER BY id",
                JdbcReservationRepository::map, PENDING, APPROVED, now);
    }

    @Override
    public void save(ReservationBean reservation) {
        reservation.setId(jdbc.insert("""
                INSERT INTO reservations (member_id, book_id, reservation_date, status, expiry_date)
                VALUES (?, ?, ?, ?, ?)
                """,
                reservation.getMemberId(), reservation.getBookId(),
                reservation.getReservationDate(), reservation.getStatus(),
                reservation.getExpiryDate()));
    }

    @Override
    public boolean update(ReservationBean reservation) {
        return jdbc.update("""
                UPDATE reservations
                SET member_id = ?, book_id = ?, reservation_date = ?, status = ?, expiry_date = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                reservation.getMemberId(), reservation.getBookId(),
                reservation.getReservationDate(), reservation.getStatus(),
                reservation.getExpiryDate(), reservation.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM reservations WHERE id = ?", id) > 0;
    }

    @Override
    public int deleteByBook(int bookId) {
        return jdbc.update("DELETE FROM reservations WHERE book_id = ?", bookId);
    }

    private static ReservationBean map(ResultSet row) throws SQLException {
        ReservationBean reservation = new ReservationBean();
        reservation.setId(row.getInt("id"));
        reservation.setMemberId(row.getInt("member_id"));
        reservation.setBookId(row.getInt("book_id"));
        reservation.setReservationDate(row.getObject("reservation_date", LocalDateTime.class));
        reservation.setStatus(row.getString("status"));
        reservation.setExpiryDate(row.getObject("expiry_date", LocalDateTime.class));
        return reservation;
    }
}
