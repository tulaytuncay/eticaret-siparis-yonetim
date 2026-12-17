package com.eticaret.pattern.factory;

import com.eticaret.model.Admin;
import com.eticaret.model.Customer;
import com.eticaret.model.Role;
import com.eticaret.model.User;
import com.eticaret.util.DateUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * TASARIM DESENI: FACTORY
 *
 * Problem: Veritabanindaki "users" tablosunda musteri ve yonetici ayni tabloda, "role" sutunuyla
 * ayrilarak tutulur. Bir satiri okurken Customer mi Admin mi olusturacagimiza karar vermek gerekir.
 * Bu karari DAO'ya, giris ekranina, kayit servisine ayri ayri yazarsak kod tekrarlanir ve
 * yeni bir rol (ornegin "Kargo Gorevlisi") eklendiginde her yeri degistirmek gerekir.
 *
 * Cozum: Nesne olusturma sorumlulugu bu fabrikada toplanir. Istemci yalnizca "su rolde bir
 * kullanici ver" der; hangi somut sinifin olusturulacagini fabrika bilir. Istemci sadece
 * abstract User tipini gorur. Yeni rol eklemek = CREATORS haritasina tek satir eklemek.
 */
public final class UserFactory {

    private static final Map<Role, Supplier<User>> CREATORS = new EnumMap<>(Role.class);

    static {
        CREATORS.put(Role.CUSTOMER, Customer::new);
        CREATORS.put(Role.ADMIN, Admin::new);
    }

    private UserFactory() {
    }

    /** Verilen rol icin bos bir kullanici nesnesi olusturur. */
    public static User create(Role role) {
        Supplier<User> creator = CREATORS.get(role);
        if (creator == null) {
            throw new IllegalArgumentException("Desteklenmeyen rol: " + role);
        }
        return creator.get();
    }

    /** Kayit ekranindan gelen bilgilerle yeni bir musteri olusturur. */
    public static Customer createCustomer(String username, String email, String fullName, String phone, String address) {
        Customer customer = (Customer) create(Role.CUSTOMER);
        customer.setUsername(username);
        customer.setEmail(email);
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setAddress(address);
        return customer;
    }

    /** Veritabani satirindan (role sutununa bakarak) dogru turde kullanici olusturur. */
    public static User fromResultSet(ResultSet rs) throws SQLException {
        User user = create(Role.valueOf(rs.getString("role")));
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSalt(rs.getString("salt"));
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setCreatedAt(DateUtil.fromDb(rs.getString("created_at")));
        if (user instanceof Customer customer) {
            customer.setAddress(rs.getString("address"));
        }
        return user;
    }
}
