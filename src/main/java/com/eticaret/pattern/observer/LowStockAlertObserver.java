package com.eticaret.pattern.observer;

import com.eticaret.config.AppConfig;
import com.eticaret.dao.NotificationDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.dao.UserDao;
import com.eticaret.model.OrderItem;
import com.eticaret.model.Role;
import com.eticaret.model.User;

import java.util.List;

/** Somut gozlemci #4: Yeni siparis sonrasi stogu kritik seviyenin altina dusen urunler icin yoneticileri uyarir. */
public class LowStockAlertObserver implements OrderObserver {

    private final ProductDao productDao;
    private final UserDao userDao;
    private final NotificationDao notificationDao;

    public LowStockAlertObserver(ProductDao productDao, UserDao userDao, NotificationDao notificationDao) {
        this.productDao = productDao;
        this.userDao = userDao;
        this.notificationDao = notificationDao;
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (event.type() != OrderEvent.Type.ORDER_CREATED) {
            return;
        }
        List<User> admins = userDao.findByRole(Role.ADMIN);
        for (OrderItem item : event.order().getItems()) {
            productDao.findById(item.getProductId())
                    .filter(p -> p.getStock() < AppConfig.LOW_STOCK_THRESHOLD)
                    .ifPresent(p -> admins.forEach(admin -> notificationDao.insert(admin.getId(),
                            "Kritik stok: '" + p.getName() + "' ürününden " + p.getStock() + " adet kaldı.")));
        }
    }
}
