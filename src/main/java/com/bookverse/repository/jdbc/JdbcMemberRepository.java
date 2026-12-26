package com.bookverse.repository.jdbc;

import com.bookverse.beans.MemberBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.repository.MemberRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Stores members in the {@code members} table. Email addresses are kept in lower case. */
public final class JdbcMemberRepository implements MemberRepository {

    private static final String SELECT = """
            SELECT id, full_name, email, password_hash, phone, address, role, active, created_at
            FROM members
            """;

    private final JdbcExecutor jdbc;

    public JdbcMemberRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<MemberBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE id = ?", JdbcMemberRepository::map, id);
    }

    @Override
    public List<MemberBean> findAll() {
        return jdbc.query(SELECT + "ORDER BY full_name, id", JdbcMemberRepository::map);
    }

    @Override
    public Optional<MemberBean> findByEmail(String email) {
        return jdbc.queryOne(SELECT + "WHERE email = ?", JdbcMemberRepository::map,
                normalize(email));
    }

    @Override
    public List<MemberBean> findByIds(Collection<Integer> ids) {
        return ids.isEmpty() ? List.of() : jdbc.query(
                SELECT + "WHERE id IN (" + JdbcExecutor.placeholders(ids.size()) + ")",
                JdbcMemberRepository::map, ids.toArray());
    }

    @Override
    public List<MemberBean> findNewest(int limit) {
        return jdbc.query(SELECT + "ORDER BY created_at DESC, id DESC LIMIT ?",
                JdbcMemberRepository::map, limit);
    }

    @Override
    public void save(MemberBean member) {
        member.setId(jdbc.insert("""
                INSERT INTO members (full_name, email, password_hash, phone, address, role, active)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                member.getFullName(), normalize(member.getEmail()), member.getPasswordHash(),
                member.getPhone(), member.getAddress(), member.getRole(), member.isActive()));
    }

    @Override
    public boolean update(MemberBean member) {
        return jdbc.update("""
                UPDATE members
                SET full_name = ?, email = ?, phone = ?, address = ?, role = ?, active = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                member.getFullName(), normalize(member.getEmail()), member.getPhone(),
                member.getAddress(), member.getRole(), member.isActive(), member.getId()) > 0;
    }

    @Override
    public boolean updatePasswordHash(int id, String passwordHash) {
        return jdbc.update("""
                UPDATE members SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?
                """, passwordHash, id) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM members WHERE id = ?", id) > 0;
    }

    private static String normalize(String email) {
        return email == null ? null : email.toLowerCase(Locale.ROOT);
    }

    private static MemberBean map(ResultSet row) throws SQLException {
        MemberBean member = new MemberBean();
        member.setId(row.getInt("id"));
        member.setFullName(row.getString("full_name"));
        member.setEmail(row.getString("email"));
        member.setPasswordHash(row.getString("password_hash"));
        member.setPhone(row.getString("phone"));
        member.setAddress(row.getString("address"));
        member.setRole(row.getString("role"));
        member.setActive(row.getBoolean("active"));
        member.setCreatedAt(row.getObject("created_at", LocalDateTime.class));
        return member;
    }
}
