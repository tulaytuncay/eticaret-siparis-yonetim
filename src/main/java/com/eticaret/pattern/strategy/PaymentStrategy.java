package com.eticaret.pattern.strategy;

import java.math.BigDecimal;

/**
 * TASARIM DESENI: STRATEGY (ek desen #1)
 *
 * Problem: Musteri odemeyi farkli yontemlerle yapabilir (kredi karti, kapida odeme, havale).
 * Her yontemin dogrulamasi, ek ucreti ve odeme sonrasi durumu farklidir. Bunu siparis kodunun
 * icinde "if (yontem == KART) ... else if (yontem == KAPIDA) ..." diye yazarsak her yeni yontem
 * siparis kodunu degistirmeyi gerektirir.
 *
 * Cozum: Her odeme yontemi bu arayuzu uygulayan ayri bir siniftir (bir "strateji").
 * CheckoutFacade hangi stratejinin geldigini bilmez; yalnizca calculateFee() ve pay() cagirir.
 * Strateji calisma zamaninda (kullanicinin secimine gore) degistirilebilir.
 */
public interface PaymentStrategy {

    /** Ekranda ve veritabaninda gorunen yontem adi. */
    String getName();

    /** Bu yonteme ozgu ek ucret (ornegin kapida odeme hizmet bedeli). */
    BigDecimal calculateFee(BigDecimal subtotal);

    /** Odeme bilgilerini dogrular; hataliysa BusinessException firlatir. */
    void validate();

    /** Odemeyi SIMULE eder (gercek odeme altyapisi yok). */
    PaymentResult pay(BigDecimal amount);
}
