package com.eticaret.dao;

import com.eticaret.model.Customer;
import com.eticaret.model.Role;
import com.eticaret.model.User;
import com.eticaret.pattern.factory.UserFactory;
import com.eticaret.util.DateUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDao extends BaseDao<User> {

    @Override
    protected String getTableName() {
        return "users";
    }

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        // Customer mi Admin mi? Kararı Factory verir.
        return UserFactory.fromResultSet(rs);
    }

    public Optional<User> findByUsernameOrEmail(String login) {
        return queryOne("SELECT * FROM users WHERE username = ? OR email = ?", login, login.toLowerCase());
    }

    public boolean existsByUsername(String username, int excludeId) {
        return queryInt("SELECT COUNT(*) FROM users WHERE username = ? AND id <> ?", username, excludeId) > 0;
    }

    public boolean existsByEmail(String email, int excludeId) {
        return queryInt("SELECT COUNT(*) FROM users WHERE email = ? AND id <> ?", email, excludeId) > 0;
    }

    public List<User> findByRole(Role role) {
        return query("SELECT * FROM users WHERE role = ?", role);
    }

    public int insert(User user) {
        String address = user instanceof Customer c ? c.getAddress() : null;
        int id = insert("INSERT INTO users(username, email, password_hash, salt, full_name, phone, address, role, created_at) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)",
                user.getUsername(), user.getEmail(), user.getPasswordHash(), user.getSalt(),
                user.getFullName(), user.getPhone(), address, user.getRole(), DateUtil.nowAsString());
        user.setId(id);
        return id;
    }

    public void updateProfile(User user) {
        String address = user instanceof Customer c ? c.getAddress() : null;
        update("UPDATE users SET full_name = ?, email = ?, phone = ?, address = ? WHERE id = ?",
                user.getFullName(), user.getEmail(), user.getPhone(), address, user.getId());
    }

    public void updatePassword(int userId, String hash, String salt) {
        update("UPDATE users SET password_hash = ?, salt = ? WHERE id = ?", hash, salt, userId);
    }
}
