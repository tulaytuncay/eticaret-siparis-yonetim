package com.eticaret.pattern.observer;

/**
 * TASARIM DESENI: OBSERVER - "Gozlemci" arayuzu.
 * Siparislerle ilgili bir olay oldugunda haberdar edilmek isteyen her sinif bunu uygular.
 */
@FunctionalInterface
public interface OrderObserver {
    void onOrderEvent(OrderEvent event);
}
