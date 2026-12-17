package com.eticaret.pattern.strategy;

/**
 * Odeme sonucu.
 * @param success      odeme kabul edildi mi
 * @param paymentStatus siparise yazilacak odeme durumu (Ödendi, Kapıda Ödenecek, Havale Bekleniyor)
 * @param message      kullaniciya gosterilecek aciklama
 */
public record PaymentResult(boolean success, String paymentStatus, String message) {
}
