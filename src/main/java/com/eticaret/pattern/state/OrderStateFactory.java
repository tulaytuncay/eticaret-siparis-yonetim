package com.eticaret.pattern.state;

import com.eticaret.model.OrderStatus;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * TASARIM DESENI: FACTORY (2. kullanim)
 *
 * Veritabaninda siparis durumu "SHIPPED" gibi bir metin olarak saklanir. Siparisi okurken bu metni
 * dogru OrderState nesnesine cevirmek gerekir. Bu donusum tek bir yerde, bu fabrikada yapilir;
 * DAO veya durum siniflari "new ShippedState()" gibi somut siniflari bilmek zorunda kalmaz.
 */
public final class OrderStateFactory {

    private static final Map<OrderStatus, Supplier<OrderState>> CREATORS = new EnumMap<>(OrderStatus.class);

    static {
        CREATORS.put(OrderStatus.CREATED, CreatedState::new);
        CREATORS.put(OrderStatus.CONFIRMED, ConfirmedState::new);
        CREATORS.put(OrderStatus.PREPARING, PreparingState::new);
        CREATORS.put(OrderStatus.SHIPPED, ShippedState::new);
        CREATORS.put(OrderStatus.DELIVERED, DeliveredState::new);
        CREATORS.put(OrderStatus.CANCELLED, CancelledState::new);
    }

    private OrderStateFactory() {
    }

    public static OrderState create(OrderStatus status) {
        Supplier<OrderState> creator = CREATORS.get(status);
        if (creator == null) {
            throw new IllegalArgumentException("Tanımsız sipariş durumu: " + status);
        }
        return creator.get();
    }

    public static OrderState fromDatabase(String statusName) {
        return create(OrderStatus.valueOf(statusName));
    }

    /** Yeni siparisler her zaman bu durumla baslar. */
    public static OrderState initialState() {
        return create(OrderStatus.CREATED);
    }
}
