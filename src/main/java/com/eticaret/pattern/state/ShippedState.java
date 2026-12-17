package com.eticaret.pattern.state;

import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;

import java.util.List;

/** Kargoya Verildi: yalnizca teslim edilebilir. Kargodaki siparis iptal edilemez (cancel override edilmedi). */
public class ShippedState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.SHIPPED;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of(OrderAction.DELIVER);
    }

    @Override
    public void deliver(Order order) {
        transition(order, OrderStatus.DELIVERED);
    }
}
