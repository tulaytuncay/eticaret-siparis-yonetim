package com.eticaret.dao;

import com.eticaret.model.Notification;
import com.eticaret.util.DateUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class NotificationDao extends BaseDao<Notification> {

    @Override
    protected String getTableName() {
        return "notifications";
    }

    @Override
    protected Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getInt("is_read") == 1);
        n.setCreatedAt(DateUtil.fromDb(rs.getString("created_at")));
        return n;
    }

    public void insert(int userId, String message) {
        insert("INSERT INTO notifications(user_id, message, is_read, created_at) VALUES (?,?,0,?)",
                userId, message, DateUtil.nowAsString());
    }

    public List<Notification> findByUser(int userId) {
        return query("SELECT * FROM notifications WHERE user_id = ? ORDER BY id DESC", userId);
    }

    public int countUnread(int userId) {
        return queryInt("SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0", userId);
    }

    public void markAllRead(int userId) {
        update("UPDATE notifications SET is_read = 1 WHERE user_id = ?", userId);
    }
}
