package com.eticaret.dao;

import com.eticaret.exception.DataAccessException;
import com.eticaret.model.Order;
import com.eticaret.model.OrderItem;
import com.eticaret.model.OrderStatus;
import com.eticaret.model.OrderStatusHistory;
import com.eticaret.pattern.state.OrderStateFactory;
import com.eticaret.service.OrderFilter;
import com.eticaret.util.DateUtil;
import com.eticaret.util.MoneyUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDao extends BaseDao<Order> {

    @Override
    protected String getTableName() {
        return "orders";
    }

    @Override
    protected String getSelectClause() {
        return "SELECT o.*, u.full_name AS customer_name FROM orders o JOIN users u ON u.id = o.customer_id";
    }

    @Override
    protected String getIdColumn() {
        return "o.id";
    }

    @Override
    protected Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setOrderDate(DateUtil.fromDb(rs.getString("order_date")));
        // Veritabanindaki metin durum -> State nesnesi (Factory)
        o.setState(OrderStateFactory.fromDatabase(rs.getString("status")));
        o.setSubtotal(MoneyUtil.of(rs.getDouble("subtotal")));
        o.setPaymentFee(MoneyUtil.of(rs.getDouble("payment_fee")));
        o.setTotalAmount(MoneyUtil.of(rs.getDouble("total_amount")));
        o.setShippingAddress(rs.getString("shipping_address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        return o;
    }

    /** Siparisi kalemleriyle birlikte getirir. */
    public Optional<Order> findWithItems(int orderId) {
        Optional<Order> order = findById(orderId);
        order.ifPresent(o -> o.setItems(findItems(orderId)));
        return order;
    }

    public List<Order> findByCustomer(int customerId) {
        return query(getSelectClause() + " WHERE o.customer_id = ? ORDER BY o.id DESC", customerId);
    }

    /** Yonetici filtresi: musteri adi/kullanici adi, tarih araligi ve durum. */
    public List<Order> search(OrderFilter filter) {
        StringBuilder sql = new StringBuilder(getSelectClause()).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (filter.customerText() != null && !filter.customerText().isBlank()) {
            sql.append(" AND (LOWER(u.full_name) LIKE ? OR LOWER(u.username) LIKE ?)");
            String like = "%" + filter.customerText().trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (filter.fromDate() != null) {
            sql.append(" AND date(o.order_date) >= ?");
            params.add(filter.fromDate().toString());
        }
        if (filter.toDate() != null) {
            sql.append(" AND date(o.order_date) <= ?");
            params.add(filter.toDate().toString());
        }
        if (filter.status() != null) {
            sql.append(" AND o.status = ?");
            params.add(filter.status());
        }
        sql.append(" ORDER BY o.id DESC");
        return query(sql.toString(), params.toArray());
    }

    public int insert(Order o) {
        int id = insert("INSERT INTO orders(customer_id, order_date, status, subtotal, payment_fee, total_amount, "
                        + "shipping_address, payment_method, payment_status) VALUES (?,?,?,?,?,?,?,?,?)",
                o.getCustomerId(), DateUtil.toDb(o.getOrderDate()), o.getStatus(), o.getSubtotal(), o.getPaymentFee(),
                o.getTotalAmount(), o.getShippingAddress(), o.getPaymentMethod(), o.getPaymentStatus());
        o.setId(id);
        for (OrderItem item : o.getItems()) {
            item.setOrderId(id);
            item.setId(insert("INSERT INTO order_items(order_id, product_id, product_name, unit_price, quantity) VALUES (?,?,?,?,?)",
                    id, item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity()));
        }
        return id;
    }

    public void updateStatus(int orderId, OrderStatus status) {
        update("UPDATE orders SET status = ? WHERE id = ?", status, orderId);
    }

    public void updatePaymentStatus(int orderId, String paymentStatus) {
        update("UPDATE orders SET payment_status = ? WHERE id = ?", paymentStatus, orderId);
    }

    public List<OrderItem> findItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = connection().prepareStatement("SELECT * FROM order_items WHERE order_id = ? ORDER BY id")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setUnitPrice(MoneyUtil.of(rs.getDouble("unit_price")));
                    item.setQuantity(rs.getInt("quantity"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Sipariş kalemleri okunamadı: " + e.getMessage(), e);
        }
        return items;
    }

    public void insertHistory(int orderId, OrderStatus oldStatus, OrderStatus newStatus, int changedBy) {
        insert("INSERT INTO order_status_history(order_id, old_status, new_status, changed_by, changed_at) VALUES (?,?,?,?,?)",
                orderId, oldStatus, newStatus, changedBy, DateUtil.nowAsString());
    }

    public List<OrderStatusHistory> findHistory(int orderId) {
        List<OrderStatusHistory> list = new ArrayList<>();
        String sql = "SELECT h.*, u.full_name AS changed_by_name FROM order_status_history h "
                + "LEFT JOIN users u ON u.id = h.changed_by WHERE h.order_id = ? ORDER BY h.id";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String old = rs.getString("old_status");
                    list.add(new OrderStatusHistory(
                            old == null ? null : OrderStatus.valueOf(old),
                            OrderStatus.valueOf(rs.getString("new_status")),
                            rs.getString("changed_by_name"),
                            DateUtil.fromDb(rs.getString("changed_at"))));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Sipariş geçmişi okunamadı: " + e.getMessage(), e);
        }
        return list;
    }
}
