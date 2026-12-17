package com.eticaret.config;

import com.eticaret.exception.DataAccessException;
import com.eticaret.util.DateUtil;
import com.eticaret.util.PasswordHasher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Uygulama ilk kez acildiginda tablolari olusturur ve ornek verileri ekler.
 * Tablolar "IF NOT EXISTS" ile olusturuldugu icin uygulama tekrar acildiginda
 * mevcut veriler korunur (kalici veri saklama gereksinimi).
 */
final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    static void initialize(Connection conn) throws SQLException {
        runSchema(conn);
        if (isEmpty(conn, "users")) {
            seed(conn);
        }
    }

    private static void runSchema(Connection conn) throws SQLException {
        String sql;
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new DataAccessException("schema.sql bulunamadı", null);
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("schema.sql okunamadı", e);
        }
        try (Statement st = conn.createStatement()) {
            for (String part : sql.split(";")) {
                String stmt = stripComments(part).trim();
                if (!stmt.isEmpty()) {
                    st.execute(stmt);
                }
            }
        }
    }

    private static String stripComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\n")) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static boolean isEmpty(Connection conn, String table) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    /** Ornek kullanicilar, kategoriler ve urunler. Sunumda bos ekranla baslamamak icin. */
    private static void seed(Connection conn) throws SQLException {
        insertUser(conn, "admin", "admin@eticaret.com", "admin123", "Sistem Yöneticisi", "05550000000", null, "ADMIN");
        insertUser(conn, "musteri", "musteri@eticaret.com", "musteri123", "Ayşe Yılmaz", "05551112233",
                "Karakaş Mah. Atatürk Cad. No:10 Merkez / Kırklareli", "CUSTOMER");

        String[][] categories = {
                {"Elektronik", "Telefon, bilgisayar ve aksesuarlar"},
                {"Kitap", "Roman, ders ve bilim kitapları"},
                {"Giyim", "Kadın, erkek ve çocuk giyim"},
                {"Ev & Yaşam", "Mutfak ve ev gereçleri"}
        };
        for (String[] c : categories) {
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO categories(name, description) VALUES (?, ?)")) {
                ps.setString(1, c[0]);
                ps.setString(2, c[1]);
                ps.executeUpdate();
            }
        }

        Object[][] products = {
                {"Kablosuz Kulaklık", "Bluetooth 5.3, 30 saat pil ömrü", 899.90, 25, 1},
                {"Mekanik Klavye", "Türkçe Q, kırmızı switch", 1249.00, 12, 1},
                {"USB-C Şarj Aleti 65W", "Hızlı şarj destekli", 449.50, 4, 1},
                {"Temiz Kod (Clean Code)", "Robert C. Martin - yazılım klasiği", 320.00, 30, 2},
                {"Tasarım Desenleri", "Nesne yönelimli yazılımın yeniden kullanılabilir öğeleri", 410.00, 8, 2},
                {"Pamuklu Tişört", "%100 pamuk, unisex", 249.99, 50, 3},
                {"Kapüşonlu Sweatshirt", "Kışlık, şardonlu", 599.00, 15, 3},
                {"Çelik Termos 750 ml", "12 saat sıcak tutar", 379.00, 20, 4},
                {"Seramik Kupa Seti", "4'lü set", 289.00, 3, 4}
        };
        for (Object[] p : products) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO products(name, description, price, stock, category_id, active, created_at) VALUES (?,?,?,?,?,1,?)")) {
                ps.setString(1, (String) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setDouble(3, (Double) p[2]);
                ps.setInt(4, (Integer) p[3]);
                ps.setInt(5, (Integer) p[4]);
                ps.setString(6, DateUtil.nowAsString());
                ps.executeUpdate();
            }
        }
    }

    private static void insertUser(Connection conn, String username, String email, String password,
                                   String fullName, String phone, String address, String role) throws SQLException {
        String salt = PasswordHasher.newSalt();
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username, email, password_hash, salt, full_name, phone, address, role, created_at) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, PasswordHasher.hash(password, salt));
            ps.setString(4, salt);
            ps.setString(5, fullName);
            ps.setString(6, phone);
            ps.setString(7, address);
            ps.setString(8, role);
            ps.setString(9, DateUtil.nowAsString());
            ps.executeUpdate();
        }
    }
}
