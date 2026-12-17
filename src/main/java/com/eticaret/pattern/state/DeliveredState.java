package com.eticaret.pattern.state;

import com.eticaret.model.OrderStatus;

import java.util.List;

/**
 * Teslim Edildi: SON durum. Hicbir gecis metodu override edilmedigi icin
 * bu durumdaki siparis hicbir duruma gecirilemez (yonerge kurali).
 */
public class DeliveredState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of();
    }
}
