package com.eticaret.dao;

import com.eticaret.config.DatabaseConnection;
import com.eticaret.exception.DataAccessException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ABSTRACT CLASS #3: BaseDao<T>
 *
 * Tum DAO'larin ortak isi: baglanti almak, PreparedStatement hazirlamak, parametre baglamak,
 * ResultSet'i dolasip nesneye cevirmek, SQLException'i yakalamak. Bu tekrar eden kod BIR KEZ
 * burada yazilir. Her alt sinif yalnizca kendine ozgu iki seyi soyler:
 *   - getTableName()  : hangi tablo?
 *   - mapRow(rs)      : bir satir hangi nesneye donusur?
 * findById / findAll / deleteById gibi CRUD metotlari alt siniflara miras kalir.
 */
public abstract class BaseDao<T> {

    protected abstract String getTableName();

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** Alt sinif JOIN'li bir sorgu kullanmak isterse bunu override eder. */
    protected String getSelectClause() {
        return "SELECT * FROM " + getTableName();
    }

    protected String getIdColumn() {
        return "id";
    }

    protected Connection connection() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ---------- Ortak CRUD metotlari (Read & Delete) ----------

    public Optional<T> findById(int id) {
        return queryOne(getSelectClause() + " WHERE " + getIdColumn() + " = ?", id);
    }

    public List<T> findAll() {
        return query(getSelectClause());
    }

    public boolean deleteById(int id) {
        return update("DELETE FROM " + getTableName() + " WHERE id = ?", id) > 0;
    }

    // ---------- Yardimci metotlar ----------

    protected List<T> query(String sql, Object... params) {
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Sorgu çalıştırılamadı: " + e.getMessage(), e);
        }
    }

    protected Optional<T> queryOne(String sql, Object... params) {
        List<T> list = query(sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    protected int queryInt(String sql, Object... params) {
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Sorgu çalıştırılamadı: " + e.getMessage(), e);
        }
    }

    /** INSERT / UPDATE / DELETE; etkilenen satir sayisini dondurur. */
    protected int update(String sql, Object... params) {
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Kayıt güncellenemedi: " + e.getMessage(), e);
        }
    }

    /** INSERT calistirir ve yeni kaydin id'sini dondurur. */
    protected int insert(String sql, Object... params) {
        update(sql, params);
        try (Statement st = connection().createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            throw new DataAccessException("Yeni kayıt numarası alınamadı: " + e.getMessage(), e);
        }
    }

    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            int index = i + 1;
            if (p == null) {
                ps.setObject(index, null);
            } else if (p instanceof BigDecimal bd) {
                ps.setDouble(index, bd.doubleValue());
            } else if (p instanceof Boolean b) {
                ps.setInt(index, b ? 1 : 0);
            } else if (p instanceof Enum<?> e) {
                ps.setString(index, e.name());
            } else {
                ps.setObject(index, p);
            }
        }
    }
}
