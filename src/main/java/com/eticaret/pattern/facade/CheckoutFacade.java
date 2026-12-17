package com.eticaret.pattern.facade;

import com.eticaret.config.DatabaseConnection;
import com.eticaret.dao.CartDao;
import com.eticaret.dao.OrderDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.CartItem;
import com.eticaret.model.Customer;
import com.eticaret.model.Order;
import com.eticaret.model.OrderItem;
import com.eticaret.model.Product;
import com.eticaret.model.User;
import com.eticaret.pattern.observer.OrderEvent;
import com.eticaret.pattern.observer.OrderEventPublisher;
import com.eticaret.pattern.state.OrderStateFactory;
import com.eticaret.pattern.strategy.PaymentResult;
import com.eticaret.pattern.strategy.PaymentStrategy;
import com.eticaret.service.AuthorizationGuard;
import com.eticaret.util.MoneyUtil;
import com.eticaret.util.Validator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TASARIM DESENI: FACADE (ek desen #2)
 *
 * Problem: "Siparisi Tamamla" butonuna basildiginda arka planda 8-9 adim calisir:
 * sepeti oku, her urunun aktif/stokta oldugunu kontrol et, ara toplami hesapla, odeme stratejisine
 * gore ucret ekle, odemeyi al, siparisi ve kalemlerini kaydet, stoklari dus, sepeti bosalt,
 * olay yayinla. Bu adimlari arayuz kodu (Swing) tek tek cagirirsa arayuz is mantigiyla dolar,
 * adimlardan biri unutulabilir ve ayni akis baska bir yerde (ornegin web arayuzu) tekrar yazilir.
 *
 * Cozum: Tum bu karmasik alt sistem (CartDao, ProductDao, OrderDao, PaymentStrategy,
 * OrderEventPublisher, OrderStateFactory) BASIT TEK BIR METODUN arkasina saklanir: placeOrder().
 * Arayuz yalnizca facade'i bilir.
 */
public class CheckoutFacade {

    private final CartDao cartDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final OrderEventPublisher publisher;

    public CheckoutFacade(CartDao cartDao, ProductDao productDao, OrderDao orderDao, OrderEventPublisher publisher) {
        this.cartDao = cartDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.publisher = publisher;
    }

    /** Odeme oncesi ozet: ara toplam, odeme yontemi ucreti, genel toplam. */
    public BigDecimal[] previewTotals(User user, PaymentStrategy payment) {
        Customer customer = AuthorizationGuard.requireCustomer(user);
        BigDecimal subtotal = cartDao.findByCustomer(customer.getId()).stream()
                .map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fee = payment.calculateFee(subtotal);
        return new BigDecimal[]{MoneyUtil.scale(subtotal), MoneyUtil.scale(fee), MoneyUtil.scale(subtotal.add(fee))};
    }

    public CheckoutResult placeOrder(User user, String shippingAddress, PaymentStrategy payment) {
        Customer customer = AuthorizationGuard.requireCustomer(user);
        String address = Validator.requireText(shippingAddress, "Teslimat adresi");
        if (address.length() < 10) {
            throw new BusinessException("Lütfen mahalle, cadde, no ve il/ilçe içeren açık bir adres giriniz.");
        }
        payment.validate();

        return DatabaseConnection.getInstance().inTransaction(() -> {
            // 1) Sepeti oku
            List<CartItem> cart = cartDao.findByCustomer(customer.getId());
            if (cart.isEmpty()) {
                throw new BusinessException("Sepetiniz boş.");
            }

            // 2) Urunleri dogrula ve siparis kalemlerini hazirla (fiyat GUNCEL urunden alinir)
            List<OrderItem> items = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;
            for (CartItem ci : cart) {
                Product p = productDao.findById(ci.getProductId())
                        .orElseThrow(() -> new BusinessException("Sepetinizdeki bir ürün artık mevcut değil."));
                if (!p.isActive()) {
                    throw new BusinessException("'" + p.getName() + "' artık satışta değil. Lütfen sepetinizden çıkarın.");
                }
                if (p.getStock() < ci.getQuantity()) {
                    throw new BusinessException("Yetersiz stok: '" + p.getName() + "' için stokta " + p.getStock()
                            + " adet var, sepetinizde " + ci.getQuantity() + " adet bulunuyor.");
                }
                OrderItem oi = new OrderItem();
                oi.setProductId(p.getId());
                oi.setProductName(p.getName());
                oi.setUnitPrice(p.getPrice());
                oi.setQuantity(ci.getQuantity());
                items.add(oi);
                subtotal = subtotal.add(oi.getLineTotal());
            }

            // 3) Odeme (STRATEGY): ucret hesapla ve odemeyi al
            BigDecimal fee = payment.calculateFee(subtotal);
            BigDecimal total = MoneyUtil.scale(subtotal.add(fee));
            PaymentResult result = payment.pay(total);
            if (!result.success()) {
                throw new BusinessException("Ödeme başarısız: " + result.message());
            }

            // 4) Siparisi olustur (baslangic durumu FACTORY'den: CREATED)
            Order order = new Order();
            order.setCustomerId(customer.getId());
            order.setCustomerName(customer.getFullName());
            order.setOrderDate(LocalDateTime.now().withNano(0));
            order.setState(OrderStateFactory.initialState());
            order.setSubtotal(MoneyUtil.scale(subtotal));
            order.setPaymentFee(MoneyUtil.scale(fee));
            order.setTotalAmount(total);
            order.setShippingAddress(address);
            order.setPaymentMethod(payment.getName());
            order.setPaymentStatus(result.paymentStatus());
            order.setItems(items);
            orderDao.insert(order);

            // 5) Stoklari dus (kosullu UPDATE: es zamanli siparislerde stok eksiye inmez)
            for (OrderItem oi : items) {
                if (!productDao.decreaseStock(oi.getProductId(), oi.getQuantity())) {
                    throw new BusinessException("'" + oi.getProductName() + "' için stok az önce tükendi.");
                }
            }

            // 6) Sepeti bosalt
            cartDao.clear(customer.getId());

            // 7) Olay yayinla (OBSERVER): bildirim, gecmis kaydi, kritik stok uyarisi
            publisher.publish(OrderEvent.created(order, customer));

            return new CheckoutResult(order, result.message());
        });
    }

    public record CheckoutResult(Order order, String paymentMessage) {
    }
}
