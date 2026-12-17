package com.eticaret.pattern.strategy;

import com.eticaret.exception.BusinessException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Somut strateji: Kredi karti ile odeme (simulasyon). Ek ucret yok, odeme aninda "Ödendi" olur. */
public class CreditCardPayment implements PaymentStrategy {

    private final String cardHolder;
    private final String cardNumber;
    private final String expiry;   // AA/YY
    private final String cvv;

    public CreditCardPayment(String cardHolder, String cardNumber, String expiry, String cvv) {
        this.cardHolder = cardHolder == null ? "" : cardHolder.trim();
        this.cardNumber = cardNumber == null ? "" : cardNumber.replaceAll("\\s", "");
        this.expiry = expiry == null ? "" : expiry.trim();
        this.cvv = cvv == null ? "" : cvv.trim();
    }

    @Override
    public String getName() {
        return "Kredi Kartı";
    }

    @Override
    public BigDecimal calculateFee(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }

    @Override
    public void validate() {
        if (cardHolder.isEmpty()) {
            throw new BusinessException("Kart üzerindeki isim boş bırakılamaz.");
        }
        if (!cardNumber.matches("\\d{16}") || !passesLuhn(cardNumber)) {
            throw new BusinessException("Geçerli bir 16 haneli kart numarası giriniz. (Test için: 4111 1111 1111 1111)");
        }
        if (!cvv.matches("\\d{3}")) {
            throw new BusinessException("CVV 3 haneli olmalıdır.");
        }
        try {
            YearMonth exp = YearMonth.parse(expiry, DateTimeFormatter.ofPattern("MM/yy"));
            if (exp.isBefore(YearMonth.now())) {
                throw new BusinessException("Kartın son kullanma tarihi geçmiş.");
            }
        } catch (DateTimeParseException e) {
            throw new BusinessException("Son kullanma tarihi AA/YY formatında olmalıdır (örn. 08/28).");
        }
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        String masked = "**** **** **** " + cardNumber.substring(12);
        return new PaymentResult(true, "Ödendi", masked + " numaralı karttan çekim yapıldı (simülasyon).");
    }

    /** Kart numaralarinin dogrulugunu kontrol eden standart Luhn algoritmasi. */
    private static boolean passesLuhn(String number) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int d = number.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
