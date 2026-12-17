package com.eticaret.dao;

import com.eticaret.model.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CategoryDao extends BaseDao<Category> {

    @Override
    protected String getTableName() {
        return "categories";
    }

    @Override
    protected Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
    }

    @Override
    public List<Category> findAll() {
        return query("SELECT * FROM categories ORDER BY name");
    }

    public int insert(Category c) {
        int id = insert("INSERT INTO categories(name, description) VALUES (?, ?)", c.getName(), c.getDescription());
        c.setId(id);
        return id;
    }

    public void update(Category c) {
        update("UPDATE categories SET name = ?, description = ? WHERE id = ?", c.getName(), c.getDescription(), c.getId());
    }

    public boolean existsByName(String name, int excludeId) {
        return queryInt("SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ?", name, excludeId) > 0;
    }

    public int countProducts(int categoryId) {
        return queryInt("SELECT COUNT(*) FROM products WHERE category_id = ?", categoryId);
    }
}
