package org.example.springlab5.catalog.repository;

import org.example.springlab5.catalog.model.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTemplateCategoryRepository implements CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Category> rowMapper = (rs, rowNum) -> {
        Long parentId = rs.getObject("parent_id", Long.class);
        return new Category(rs.getLong("id"), rs.getString("name"), parentId);
    };

    public JdbcTemplateCategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            String sql = "INSERT INTO categories (name, parent_id) VALUES (?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"});
                ps.setString(1, category.getName());
                if (category.getParentId() != null) {
                    ps.setLong(2, category.getParentId());
                } else {
                    ps.setNull(2, Types.BIGINT);
                }
                return ps;
            }, keyHolder);

            if (keyHolder.getKey() != null) {
                category.setId(keyHolder.getKey().longValue());
            }
            return category;
        } else {
            String sql = "UPDATE categories SET name = ?, parent_id = ? WHERE id = ?";
            jdbcTemplate.update(sql, category.getName(), category.getParentId(), category.getId());
            return category;
        }
    }

    @Override
    public Optional<Category> findById(Long id) {
        String sql = "SELECT id, name, parent_id FROM categories WHERE id = ?";
        List<Category> list = jdbcTemplate.query(sql, rowMapper, id);
        return list.stream().findFirst();
    }

    @Override
    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT id, name, parent_id FROM categories ORDER BY id", rowMapper);
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        if (parentId == null) {
            return jdbcTemplate.query("SELECT id, name, parent_id FROM categories WHERE parent_id IS NULL ORDER BY id", rowMapper);
        }
        return jdbcTemplate.query("SELECT id, name, parent_id FROM categories WHERE parent_id = ? ORDER BY id", rowMapper, parentId);
    }

    @Override
    public List<Category> findByNameContaining(String keyword) {
        String sql = "SELECT id, name, parent_id FROM categories WHERE LOWER(name) LIKE LOWER(?) ORDER BY id";
        return jdbcTemplate.query(sql, rowMapper, "%" + keyword + "%");
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }
}