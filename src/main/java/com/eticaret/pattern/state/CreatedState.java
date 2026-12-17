package com.eticaret.pattern.state;

import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;

import java.util.List;

/** Oluşturuldu: yonetici onaylayabilir; musteri veya yonetici iptal edebilir. */
public class CreatedState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CREATED;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of(OrderAction.CONFIRM, OrderAction.CANCEL);
    }

    @Override
    public void confirm(Order order) {
        transition(order, OrderStatus.CONFIRMED);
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
