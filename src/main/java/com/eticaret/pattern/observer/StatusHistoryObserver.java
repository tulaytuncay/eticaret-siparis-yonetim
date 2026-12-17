package com.eticaret.pattern.observer;

import com.eticaret.dao.OrderDao;

/** Somut gozlemci #2: Her olayi order_status_history tablosuna yazar (siparis takibi icin). */
public class StatusHistoryObserver implements OrderObserver {

    private final OrderDao orderDao;

    public StatusHistoryObserver(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        orderDao.insertHistory(event.order().getId(), event.oldStatus(), event.newStatus(), event.actor().getId());
    }
}
