package com.eticaret.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Somut strateji: Havale/EFT. %2 indirim uygulanir (negatif ucret), odeme yonetici onayini bekler. */
public class BankTransferPayment implements PaymentStrategy {

    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.02");

    @Override
    public String getName() {
        return "Havale / EFT";
    }

    @Override
    public BigDecimal calculateFee(BigDecimal subtotal) {
        return subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP).negate();
    }

    @Override
    public void validate() {
        // Ek bilgi gerekmez
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        return new PaymentResult(true, "Havale Bekleniyor",
                "Lütfen tutarı TR00 0000 0000 0000 0000 0000 00 IBAN'ına sipariş numarası açıklamasıyla gönderiniz.");
    }
}
