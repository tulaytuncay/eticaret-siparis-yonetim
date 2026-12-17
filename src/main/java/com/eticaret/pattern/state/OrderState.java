package com.eticaret.pattern.state;

import com.eticaret.exception.BusinessException;
import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;

import java.util.List;

/**
 * TASARIM DESENI: STATE   +   ABSTRACT CLASS #2
 *
 * Problem: Bir siparisin ne yapabilecegi o anki durumuna baglidir. "Teslim Edildi" bir siparis
 * iptal edilemez, "Olusturuldu" bir siparis dogrudan kargoya verilemez... Bunu Order icinde
 * if/switch ile yazarsak her metotta durum kontrolu tekrarlanir, yeni bir durum eklemek icin
 * tum metotlari degistirmek gerekir (Open/Closed ilkesine aykiri).
 *
 * Cozum: Her durum ayri bir sinif olur. Bu abstract sinif TUM gecisleri varsayilan olarak
 * YASAKLAR (hata firlatir). Her somut durum yalnizca kendisi icin gecerli gecisleri override eder.
 * Boylece "teslim edilmis siparis iptal edilemez" kurali, DeliveredState'in cancel() metodunu
 * override ETMEMESIYLE kendiliginden saglanir.
 *
 * Gecis diyagrami:
 *   CREATED -> CONFIRMED -> PREPARING -> SHIPPED -> DELIVERED
 *      |           |            |
 *      +-----------+------------+-----> CANCELLED
 */
public abstract class OrderState {

    public abstract OrderStatus getStatus();

    /** Bu durumda arayuzde hangi butonlarin aktif olacagi. */
    public abstract List<OrderAction> getAvailableActions();

    public void confirm(Order order) {
        throw invalidTransition("onaylanamaz");
    }

    public void prepare(Order order) {
        throw invalidTransition("hazırlanmaya alınamaz");
    }

    public void ship(Order order) {
        throw invalidTransition("kargoya verilemez");
    }

    public void deliver(Order order) {
        throw invalidTransition("teslim edildi olarak işaretlenemez");
    }

    public void cancel(Order order) {
        throw invalidTransition("iptal edilemez");
    }

    /** Musteri kendi siparisini bu durumdayken iptal edebilir mi? (Varsayilan: hayir) */
    public boolean isCancellableByCustomer() {
        return false;
    }

    /** Ortak yardimci: durum degistirme islemi tek bir yerde yapilir. */
    protected void transition(Order order, OrderStatus next) {
        order.setState(OrderStateFactory.create(next));
    }

    protected BusinessException invalidTransition(String action) {
        return new BusinessException("'" + getStatus().getLabel() + "' durumundaki sipariş " + action + ".");
    }
}
