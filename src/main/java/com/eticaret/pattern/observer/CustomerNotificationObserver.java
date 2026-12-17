package com.eticaret.pattern.observer;

import com.eticaret.dao.NotificationDao;
import com.eticaret.model.Order;
import com.eticaret.util.MoneyUtil;

/** Somut gozlemci #3: Siparis olusturuldugunda / durumu degistiginde musteriye bildirim kaydeder. */
public class CustomerNotificationObserver implements OrderObserver {

    private final NotificationDao notificationDao;

    public CustomerNotificationObserver(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        Order order = event.order();
        String message = event.type() == OrderEvent.Type.ORDER_CREATED
                ? "#" + order.getId() + " numaralı siparişiniz alındı. Tutar: " + MoneyUtil.format(order.getTotalAmount())
                : "#" + order.getId() + " numaralı siparişinizin durumu '" + event.oldStatus().getLabel()
                + "' → '" + event.newStatus().getLabel() + "' olarak güncellendi.";
        notificationDao.insert(order.getCustomerId(), message);
    }
}
