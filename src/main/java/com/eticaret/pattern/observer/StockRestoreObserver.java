package com.eticaret.pattern.observer;

import com.eticaret.dao.OrderDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.model.OrderItem;

/**
 * Somut gozlemci #1: Siparis IPTAL edildiginde, siparisteki urunlerin stogunu geri yukler.
 * (Yonerge: "Siparis iptalinde stok geri yukleme gibi ilgili is kurallari uygulanmalidir.")
 */
public class StockRestoreObserver implements OrderObserver {

    private final ProductDao productDao;
    private final OrderDao orderDao;

    public StockRestoreObserver(ProductDao productDao, OrderDao orderDao) {
        this.productDao = productDao;
        this.orderDao = orderDao;
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (!event.isCancellation()) {
            return;
        }
        for (OrderItem item : orderDao.findItems(event.order().getId())) {
            productDao.increaseStock(item.getProductId(), item.getQuantity());
        }
    }
}
