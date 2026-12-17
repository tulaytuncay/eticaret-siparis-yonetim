package com.eticaret.pattern.strategy;

import com.eticaret.config.AppConfig;

import java.math.BigDecimal;

/** Somut strateji: Kapida odeme. Sabit hizmet bedeli eklenir; odeme teslimatta alinacaktir. */
public class CashOnDeliveryPayment implements PaymentStrategy {

    @Override
    public String getName() {
        return "Kapıda Ödeme";
    }

    @Override
    public BigDecimal calculateFee(BigDecimal subtotal) {
        return AppConfig.CASH_ON_DELIVERY_FEE;
    }

    @Override
    public void validate() {
        // Ek bilgi gerekmez
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        return new PaymentResult(true, "Kapıda Ödenecek", "Ödeme teslimat sırasında alınacaktır.");
    }
}
