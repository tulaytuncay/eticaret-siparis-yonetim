package com.eticaret.dao;

import com.eticaret.model.Product;
import com.eticaret.util.DateUtil;
import com.eticaret.util.MoneyUtil;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao extends BaseDao<Product> {

    @Override
    protected String getTableName() {
        return "products";
    }

    /** Kategori adini da gostermek icin JOIN'li sorgu (BaseDao'daki varsayilani override eder). */
    @Override
    protected String getSelectClause() {
        return "SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id";
    }

    @Override
    protected String getIdColumn() {
        return "p.id";
    }

    @Override
    protected Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(MoneyUtil.of(rs.getDouble("price")));
        p.setStock(rs.getInt("stock"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setActive(rs.getInt("active") == 1);
        return p;
    }

    /** Ad, kategori ve fiyat araligina gore arama. Null olan kriterler filtreye eklenmez. */
    public List<Product> search(String name, Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, boolean onlyActive) {
        StringBuilder sql = new StringBuilder(getSelectClause()).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(p.name) LIKE ?");
            params.add("%" + name.trim().toLowerCase() + "%");
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        if (minPrice != null) {
            sql.append(" AND p.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND p.price <= ?");
            params.add(maxPrice);
        }
        if (onlyActive) {
            sql.append(" AND p.active = 1");
        }
        sql.append(" ORDER BY p.name");
        return query(sql.toString(), params.toArray());
    }

    public int insert(Product p) {
        int id = insert("INSERT INTO products(name, description, price, stock, category_id, active, created_at) VALUES (?,?,?,?,?,?,?)",
                p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getCategoryId(), p.isActive(), DateUtil.nowAsString());
        p.setId(id);
        return id;
    }

    public void update(Product p) {
        update("UPDATE products SET name = ?, description = ?, price = ?, stock = ?, category_id = ?, active = ? WHERE id = ?",
                p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getCategoryId(), p.isActive(), p.getId());
    }

    public void setActive(int productId, boolean active) {
        update("UPDATE products SET active = ? WHERE id = ?", active, productId);
    }

    public void setStock(int productId, int stock) {
        update("UPDATE products SET stock = ? WHERE id = ?", stock, productId);
    }

    /**
     * Stogu kosullu olarak dusurur. "stock >= ?" kosulu sayesinde stok asla eksiye inmez;
     * yeterli stok yoksa 0 satir etkilenir ve servis siparisi engeller.
     */
    public boolean decreaseStock(int productId, int quantity) {
        return update("UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantity, productId, quantity) == 1;
    }

    public void increaseStock(int productId, int quantity) {
        update("UPDATE products SET stock = stock + ? WHERE id = ?", quantity, productId);
    }

    public boolean isUsedInOrders(int productId) {
        return queryInt("SELECT COUNT(*) FROM order_items WHERE product_id = ?", productId) > 0;
    }
}
