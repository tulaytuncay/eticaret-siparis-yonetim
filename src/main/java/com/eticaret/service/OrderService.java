package com.eticaret.service;

import com.eticaret.config.DatabaseConnection;
import com.eticaret.dao.OrderDao;
import com.eticaret.exception.AuthorizationException;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;
import com.eticaret.model.OrderStatusHistory;
import com.eticaret.model.User;
import com.eticaret.pattern.observer.OrderEvent;
import com.eticaret.pattern.observer.OrderEventPublisher;
import com.eticaret.pattern.state.OrderAction;

import java.util.List;

/**
 * Siparis listeleme, detay ve DURUM DEGISTIRME islemleri.
 * Durum degisikligi = State deseni (gecis gecerli mi?) + Observer deseni (kimler haberdar olmali?).
 */
public class OrderService {

    private final OrderDao orderDao;
    private final OrderEventPublisher publisher;

    public OrderService(OrderDao orderDao, OrderEventPublisher publisher) {
        this.orderDao = orderDao;
        this.publisher = publisher;
    }

    public List<Order> listMyOrders(User user) {
        AuthorizationGuard.requireCustomer(user);
        return orderDao.findByCustomer(user.getId());
    }

    public List<Order> listAll(User user, OrderFilter filter) {
        AuthorizationGuard.requireAdmin(user);
        if (filter.fromDate() != null && filter.toDate() != null && filter.fromDate().isAfter(filter.toDate())) {
            throw new BusinessException("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
        }
        return orderDao.search(filter);
    }

    /** Musteri yalnizca KENDI siparisinin detayini gorebilir. */
    public Order getDetail(User user, int orderId) {
        Order order = orderDao.findWithItems(orderId).orElseThrow(() -> new BusinessException("Sipariş bulunamadı."));
        AuthorizationGuard.requireOwnerOrAdmin(user, order.getCustomerId());
        return order;
    }

    public List<OrderStatusHistory> getHistory(User user, int orderId) {
        getDetail(user, orderId); // yetki kontrolu
        return orderDao.findHistory(orderId);
    }

    /**
     * Bir siparise durum eylemi uygular (Onayla, Kargoya Ver, Iptal Et...).
     *
     * 1) Yetki: musteri yalnizca kendi siparisini ve yalnizca uygun durumdaysa IPTAL edebilir.
     * 2) State: order.perform(action) -> gecis gecersizse mevcut durum sinifi hata firlatir.
     * 3) Kalicilik: yeni durum veritabanina yazilir.
     * 4) Observer: olay yayinlanir; stok iadesi, bildirim, gecmis kaydi observer'larda yapilir.
     * Hepsi TEK transaction icindedir: bir adim hata verirse hicbiri kaydedilmez.
     */
    public Order performAction(User user, int orderId, OrderAction action) {
        return DatabaseConnection.getInstance().inTransaction(() -> {
            Order order = getDetail(user, orderId);
            if (!user.canManageStore()) {
                if (action != OrderAction.CANCEL) {
                    throw new AuthorizationException("Müşteriler yalnızca sipariş iptali yapabilir.");
                }
                if (!order.isCancellableByCustomer()) {
                    throw new BusinessException("'" + order.getStatus().getLabel()
                            + "' durumundaki siparişinizi iptal edemezsiniz. Lütfen mağaza ile iletişime geçin.");
                }
            }
            OrderStatus oldStatus = order.getStatus();
            order.perform(action);                       // STATE
            orderDao.updateStatus(order.getId(), order.getStatus());
            publisher.publish(OrderEvent.statusChanged(order, oldStatus, user)); // OBSERVER
            return order;
        });
    }
}
