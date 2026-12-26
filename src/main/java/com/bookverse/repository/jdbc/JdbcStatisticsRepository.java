package com.bookverse.repository.jdbc;

import com.bookverse.beans.Activity;
import com.bookverse.beans.LibraryStatistics;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.model.ActivityType;
import com.bookverse.model.ReservationStatus;
import com.bookverse.model.UserRole;
import com.bookverse.repository.StatisticsRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Counts records and collects events with SQL. */
public final class JdbcStatisticsRepository implements StatisticsRepository {

    private final JdbcExecutor jdbc;

    public JdbcStatisticsRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public LibraryStatistics getStatistics(LocalDate today) {
        return jdbc.queryOne("""
                SELECT (SELECT COUNT(*) FROM books) AS books,
                       (SELECT COALESCE(SUM(total_copies), 0) FROM books) AS copies,
                       (SELECT COALESCE(SUM(available_copies), 0) FROM books) AS available_copies,
                       (SELECT COUNT(*) FROM categories) AS categories,
                       (SELECT COUNT(*) FROM members WHERE role = ?) AS members,
                       (SELECT COUNT(*) FROM reservations WHERE status IN (?, ?)) AS reservations,
                       (SELECT COUNT(*) FROM borrowings WHERE return_date IS NULL) AS borrowings,
                       (SELECT COUNT(*) FROM borrowings
                        WHERE return_date IS NULL AND due_date < ?) AS overdue
                """, JdbcStatisticsRepository::mapStatistics,
                UserRole.MEMBER.name(), ReservationStatus.PENDING.name(),
                ReservationStatus.APPROVED.name(), today).orElseThrow();
    }

    @Override
    public List<Activity> findRecentActivities(int limit) {
        // The type names are those of the enum ActivityType
        return jdbc.query("""
                SELECT 'REGISTERED' AS type, full_name, NULL AS title, created_at AS event_time
                FROM members WHERE role = ?
                UNION ALL
                SELECT 'RESERVED', m.full_name, b.title, r.created_at
                FROM reservations r JOIN members m ON m.id = r.member_id
                                    JOIN books b ON b.id = r.book_id
                UNION ALL
                SELECT 'BORROWED', m.full_name, b.title, l.created_at
                FROM borrowings l JOIN members m ON m.id = l.member_id
                                  JOIN books b ON b.id = l.book_id
                UNION ALL
                SELECT 'RETURNED', m.full_name, b.title, l.updated_at
                FROM borrowings l JOIN members m ON m.id = l.member_id
                                  JOIN books b ON b.id = l.book_id
                WHERE l.return_date IS NOT NULL
                ORDER BY event_time DESC
                LIMIT ?
                """, JdbcStatisticsRepository::mapActivity, UserRole.MEMBER.name(), limit);
    }

    private static LibraryStatistics mapStatistics(ResultSet row) throws SQLException {
        LibraryStatistics statistics = new LibraryStatistics();
        statistics.setBooks(row.getInt("books"));
        statistics.setCopies(row.getInt("copies"));
        statistics.setAvailableCopies(row.getInt("available_copies"));
        statistics.setCategories(row.getInt("categories"));
        statistics.setMembers(row.getInt("members"));
        statistics.setActiveReservations(row.getInt("reservations"));
        statistics.setCurrentBorrowings(row.getInt("borrowings"));
        statistics.setOverdueBorrowings(row.getInt("overdue"));
        return statistics;
    }

    private static Activity mapActivity(ResultSet row) throws SQLException {
        Activity activity = new Activity();
        activity.setType(ActivityType.valueOf(row.getString("type")));
        activity.setMemberName(row.getString("full_name"));
        activity.setBookTitle(row.getString("title"));
        activity.setTime(row.getObject("event_time", LocalDateTime.class));
        return activity;
    }
}
