package com.eticaret.dao;

import com.eticaret.model.CartItem;
import com.eticaret.util.MoneyUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CartDao extends BaseDao<CartItem> {

    @Override
    protected String getTableName() {
        return "cart_items";
    }

    @Override
    protected String getSelectClause() {
        return "SELECT ci.*, p.name AS product_name, p.price AS unit_price, p.stock AS stock, p.active AS active "
                + "FROM cart_items ci JOIN products p ON p.id = ci.product_id";
    }

    @Override
    protected String getIdColumn() {
        return "ci.id";
    }

    @Override
    protected CartItem mapRow(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getInt("id"));
        item.setCustomerId(rs.getInt("customer_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setProductName(rs.getString("product_name"));
        item.setUnitPrice(MoneyUtil.of(rs.getDouble("unit_price")));
        item.setAvailableStock(rs.getInt("stock"));
        item.setProductActive(rs.getInt("active") == 1);
        return item;
    }

    public List<CartItem> findByCustomer(int customerId) {
        return query(getSelectClause() + " WHERE ci.customer_id = ? ORDER BY ci.id", customerId);
    }

    public Optional<CartItem> findItem(int customerId, int productId) {
        return queryOne(getSelectClause() + " WHERE ci.customer_id = ? AND ci.product_id = ?", customerId, productId);
    }

    public void insert(int customerId, int productId, int quantity) {
        insert("INSERT INTO cart_items(customer_id, product_id, quantity) VALUES (?,?,?)", customerId, productId, quantity);
    }

    public void updateQuantity(int itemId, int quantity) {
        update("UPDATE cart_items SET quantity = ? WHERE id = ?", quantity, itemId);
    }

    /** Musteri yalnizca KENDI sepetindeki satiri silebilir (customer_id kosulu). */
    public boolean delete(int itemId, int customerId) {
        return update("DELETE FROM cart_items WHERE id = ? AND customer_id = ?", itemId, customerId) > 0;
    }

    public void clear(int customerId) {
        update("DELETE FROM cart_items WHERE customer_id = ?", customerId);
    }
}
