package com.eticaret.pattern.observer;

import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;
import com.eticaret.model.User;

/**
 * Observer'lara iletilen olay nesnesi: ne oldu, hangi sipariste, kim yapti.
 * oldStatus, yeni olusturulan sipariste null'dir.
 */
public record OrderEvent(Type type, Order order, OrderStatus oldStatus, OrderStatus newStatus, User actor) {

    public enum Type {
        ORDER_CREATED,
        STATUS_CHANGED
    }

    public static OrderEvent created(Order order, User actor) {
        return new OrderEvent(Type.ORDER_CREATED, order, null, order.getStatus(), actor);
    }

    public static OrderEvent statusChanged(Order order, OrderStatus oldStatus, User actor) {
        return new OrderEvent(Type.STATUS_CHANGED, order, oldStatus, order.getStatus(), actor);
    }

    public boolean isCancellation() {
        return type == Type.STATUS_CHANGED && newStatus == OrderStatus.CANCELLED;
    }
}
