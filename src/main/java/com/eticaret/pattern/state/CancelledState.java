package com.eticaret.pattern.state;

import com.eticaret.model.OrderStatus;

import java.util.List;

/** İptal Edildi: SON durum. Iptal edilmis siparis tekrar aktif edilemez. */
public class CancelledState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }

    @Override
    public List<OrderAction> getAvailableActions() {
        return List.of();
    }
}
