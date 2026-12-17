package com.eticaret.pattern.state;

import com.eticaret.model.Order;

import java.util.function.BiConsumer;

/**
 * Arayuzdeki durum butonlari. Her eylem, OrderState'in hangi metodunu cagiracagini
 * kendisi tasir (method reference). Boylece eylemi uygulamak icin switch-case gerekmez.
 */
public enum OrderAction {
    CONFIRM("Onayla", OrderState::confirm),
    PREPARE("Hazırlamaya Başla", OrderState::prepare),
    SHIP("Kargoya Ver", OrderState::ship),
    DELIVER("Teslim Edildi", OrderState::deliver),
    CANCEL("İptal Et", OrderState::cancel);

    private final String label;
    private final BiConsumer<OrderState, Order> handler;

    OrderAction(String label, BiConsumer<OrderState, Order> handler) {
        this.label = label;
        this.handler = handler;
    }

    public void applyTo(OrderState state, Order order) {
        handler.accept(state, order);
    }

    public String getLabel() {
        return label;
    }
}
