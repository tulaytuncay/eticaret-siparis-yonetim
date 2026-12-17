package com.eticaret.pattern.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * TASARIM DESENI: OBSERVER - "Yayinci" (Subject).
 *
 * Problem: Bir siparisin durumu degistiginde BIRDEN FAZLA is yapilmasi gerekir:
 *   - iptal edildiyse stok geri yuklenmeli,
 *   - musteriye bildirim gitmeli,
 *   - durum gecmisine kayit dusulmeli,
 *   - acik olan yonetici ekrani yenilenmeli...
 * Bunlarin hepsini OrderService icine yazarsak servis her seyi bilen dev bir sinifa doner
 * ve yeni bir tepki eklemek icin servisi degistirmek gerekir.
 *
 * Cozum: OrderService yalnizca "bu oldu" diye OLAY YAYINLAR. Kimlerin dinledigini bilmez.
 * Dinleyiciler (observer) bu yayinciya abone olur. Yeni tepki = yeni bir observer sinifi + subscribe().
 */
public class OrderEventPublisher {

    // CopyOnWriteArrayList: bildirim sirasinda abone eklenip cikarilsa bile hata vermez
    private final List<OrderObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(OrderObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
    }

    public void publish(OrderEvent event) {
        for (OrderObserver observer : observers) {
            observer.onOrderEvent(event);
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
