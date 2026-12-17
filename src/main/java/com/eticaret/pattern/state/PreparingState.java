package com.eticaret.pattern.state;

import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;

import java.util.List;

/** Hazırlanıyor: kargoya verilebilir. Iptali yalnizca yonetici yapabilir (musteri icin kapali). */
public class PreparingState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PREPARING;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of(OrderAction.SHIP, OrderAction.CANCEL);
    }

    @Override
    public void ship(Order order) {
        transition(order, OrderStatus.SHIPPED);
    }

    @Override
    public void cancel(Order order) {
        transition(order, OrderStatus.CANCELLED);
    }
}
