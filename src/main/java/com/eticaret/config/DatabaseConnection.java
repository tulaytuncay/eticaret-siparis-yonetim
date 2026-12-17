package com.eticaret.config;

import com.eticaret.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * TASARIM DESENI: SINGLETON
 *
 * Problem: Uygulamanin her yerinde (DAO'lar, observer'lar, facade) ayni veritabanina
 * erisilmesi gerekiyor. Herkes kendi baglantisini acarsa SQLite dosyasi kilitlenebilir
 * ("database is locked") ve bir islemi (transaction) birden fazla baglantiya bolemeyiz.
 *
 * Cozum: Baglantiyi yoneten nesneden yalnizca BIR tane olur. Constructor private oldugu
 * icin disaridan "new" yapilamaz; tek erisim noktasi getInstance() metodudur.
 */
public final class DatabaseConnection {

    // volatile: cok is parcacikli (thread) ortamda yarim olusturulmus nesnenin gorulmesini engeller
    private static volatile DatabaseConnection instance;

    private final Connection connection;

    private DatabaseConnection() {
        try {
            connection = DriverManager.getConnection(AppConfig.DB_URL);
            try (Statement st = connection.createStatement()) {
                // SQLite'ta yabanci anahtar kontrolu varsayilan olarak kapalidir; aciyoruz
                st.execute("PRAGMA foreign_keys = ON");
            }
            DatabaseInitializer.initialize(connection);
        } catch (SQLException e) {
            throw new DataAccessException("Veritabanına bağlanılamadı: " + e.getMessage(), e);
        }
    }

    /** Double-checked locking ile tembel (lazy) ve thread-safe Singleton. */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Verilen isi tek bir transaction icinde calistirir. Herhangi bir hata olursa
     * tum degisiklikler geri alinir (rollback). Ornek: siparis olusturulurken stok
     * dusuldu ama siparis kalemi yazilamadiysa stok da eski haline doner.
     */
    public synchronized <T> T inTransaction(TransactionWork<T> work) {
        try {
            boolean oldAutoCommit = connection.getAutoCommit();
            if (!oldAutoCommit) {
                // Zaten acik bir transaction'in icindeyiz: dis transaction'a katil
                return work.execute();
            }
            connection.setAutoCommit(false);
            try {
                T result = work.execute();
                connection.commit();
                return result;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Veritabanı işlemi başarısız: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute();
    }
}
