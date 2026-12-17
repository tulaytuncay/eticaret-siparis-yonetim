package com.eticaret.pattern.observer;

import com.eticaret.dao.OrderDao;

/** Somut gozlemci #5: Karti ile odenmis bir siparis iptal edilirse odeme durumunu "İade Edildi" yapar (simulasyon). */
public class PaymentRefundObserver implements OrderObserver {

    private final OrderDao orderDao;

    public PaymentRefundObserver(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (event.isCancellation() && "Ödendi".equals(event.order().getPaymentStatus())) {
            orderDao.updatePaymentStatus(event.order().getId(), "İade Edildi");
            event.order().setPaymentStatus("İade Edildi");
        } else if (event.isCancellation()) {
            orderDao.updatePaymentStatus(event.order().getId(), "İptal");
            event.order().setPaymentStatus("İptal");
        }
    }
}
