package com.bookverse.repository.jdbc;

import com.bookverse.beans.AnnouncementBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.repository.AnnouncementRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Stores announcements in the {@code announcements} table. */
public final class JdbcAnnouncementRepository implements AnnouncementRepository {

    private static final String SELECT =
            "SELECT id, title, content, category, published_at, active FROM announcements ";
    private static final String NEWEST_FIRST = "ORDER BY published_at DESC NULLS FIRST, id DESC";

    private final JdbcExecutor jdbc;

    public JdbcAnnouncementRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<AnnouncementBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE id = ?", JdbcAnnouncementRepository::map, id);
    }

    @Override
    public List<AnnouncementBean> findAll() {
        return jdbc.query(SELECT + NEWEST_FIRST, JdbcAnnouncementRepository::map);
    }

    @Override
    public List<AnnouncementBean> findActive() {
        return jdbc.query(SELECT + "WHERE active = TRUE " + NEWEST_FIRST,
                JdbcAnnouncementRepository::map);
    }

    @Override
    public void save(AnnouncementBean announcement) {
        announcement.setId(jdbc.insert("""
                INSERT INTO announcements (title, content, category, published_at, active)
                VALUES (?, ?, ?, ?, ?)
                """,
                announcement.getTitle(), announcement.getContent(), announcement.getCategory(),
                announcement.getPublishedAt(), announcement.isActive()));
    }

    @Override
    public boolean update(AnnouncementBean announcement) {
        return jdbc.update("""
                UPDATE announcements
                SET title = ?, content = ?, category = ?, published_at = ?, active = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                announcement.getTitle(), announcement.getContent(), announcement.getCategory(),
                announcement.getPublishedAt(), announcement.isActive(),
                announcement.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM announcements WHERE id = ?", id) > 0;
    }

    private static AnnouncementBean map(ResultSet row) throws SQLException {
        AnnouncementBean announcement = new AnnouncementBean();
        announcement.setId(row.getInt("id"));
        announcement.setTitle(row.getString("title"));
        announcement.setContent(row.getString("content"));
        announcement.setCategory(row.getString("category"));
        announcement.setPublishedAt(row.getObject("published_at", LocalDateTime.class));
        announcement.setActive(row.getBoolean("active"));
        return announcement;
    }
}
