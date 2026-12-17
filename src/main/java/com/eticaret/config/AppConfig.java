package com.eticaret.config;

import java.math.BigDecimal;

/**
 * Uygulama genelindeki sabit ayarlar.
 * Veritabani dosyasi, uygulamanin calistirildigi klasorde "eticaret.db" adiyla olusur.
 */
public final class AppConfig {

    public static final String APP_TITLE = "E-Ticaret ve Sipariş Yönetim Sistemi";
    public static final String DB_URL = System.getProperty("eticaret.db.url", "jdbc:sqlite:eticaret.db");

    /** Stok bu degerin altina dusunce yoneticilere uyari gonderilir (Observer: LowStockAlertObserver). */
    public static final int LOW_STOCK_THRESHOLD = 5;

    /** Kapida odeme hizmet bedeli (Strategy: CashOnDeliveryPayment). */
    public static final BigDecimal CASH_ON_DELIVERY_FEE = new BigDecimal("15.00");

    private AppConfig() {
    }
}
