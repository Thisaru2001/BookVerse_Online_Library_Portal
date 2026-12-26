package com.bookverse.repository.jdbc;

import com.bookverse.beans.CategoryBean;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.repository.CategoryRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Stores categories in the {@code categories} table. */
public final class JdbcCategoryRepository implements CategoryRepository {

    private static final String SELECT = "SELECT id, name, description FROM categories ";

    private final JdbcExecutor jdbc;

    public JdbcCategoryRepository(JdbcExecutor jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CategoryBean> findById(int id) {
        return jdbc.queryOne(SELECT + "WHERE id = ?", JdbcCategoryRepository::map, id);
    }

    @Override
    public Optional<CategoryBean> findByName(String name) {
        return jdbc.queryOne(SELECT + "WHERE name = ?", JdbcCategoryRepository::map, name);
    }

    @Override
    public List<CategoryBean> findAll() {
        return jdbc.query(SELECT + "ORDER BY name", JdbcCategoryRepository::map);
    }

    @Override
    public boolean hasBooks(int id) {
        return jdbc.queryOne("SELECT 1 FROM books WHERE category_id = ? LIMIT 1",
                row -> true, id).isPresent();
    }

    @Override
    public Map<Integer, Integer> countBooks() {
        return jdbc.query("SELECT category_id, COUNT(*) FROM books GROUP BY category_id",
                        row -> Map.entry(row.getInt(1), row.getInt(2))).stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public void save(CategoryBean category) {
        category.setId(jdbc.insert("INSERT INTO categories (name, description) VALUES (?, ?)",
                category.getName(), category.getDescription()));
    }

    @Override
    public boolean update(CategoryBean category) {
        return jdbc.update("""
                UPDATE categories SET name = ?, description = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """, category.getName(), category.getDescription(), category.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM categories WHERE id = ?", id) > 0;
    }

    private static CategoryBean map(ResultSet row) throws SQLException {
        CategoryBean category = new CategoryBean();
        category.setId(row.getInt("id"));
        category.setName(row.getString("name"));
        category.setDescription(row.getString("description"));
        return category;
    }
}
