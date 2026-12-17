package com.eticaret.pattern.state;

import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;

import java.util.List;

/** Onaylandı: hazirlanmaya alinabilir; henuz hazirlik baslamadigi icin musteri hala iptal edebilir. */
public class ConfirmedState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CONFIRMED;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of(OrderAction.PREPARE, OrderAction.CANCEL);
    }

    @Override
    public void prepare(Order order) {
        transition(order, OrderStatus.PREPARING);
    }

    @Override
    public void cancel(Order order) {
        transition(order, OrderStatus.CANCELLED);
    }

    @Override
    public boolean isCancellableByCustomer() {
        return true;
    }
}
