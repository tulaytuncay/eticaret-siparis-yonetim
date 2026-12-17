package com.eticaret.config;

import com.eticaret.dao.CartDao;
import com.eticaret.dao.CategoryDao;
import com.eticaret.dao.NotificationDao;
import com.eticaret.dao.OrderDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.dao.UserDao;
import com.eticaret.pattern.facade.CheckoutFacade;
import com.eticaret.pattern.observer.CustomerNotificationObserver;
import com.eticaret.pattern.observer.LowStockAlertObserver;
import com.eticaret.pattern.observer.OrderEventPublisher;
import com.eticaret.pattern.observer.PaymentRefundObserver;
import com.eticaret.pattern.observer.StatusHistoryObserver;
import com.eticaret.pattern.observer.StockRestoreObserver;
import com.eticaret.service.AuthService;
import com.eticaret.service.CartService;
import com.eticaret.service.CategoryService;
import com.eticaret.service.NotificationService;
import com.eticaret.service.OrderService;
import com.eticaret.service.ProductService;

/**
 * Uygulamanin tum nesnelerini bir kez olusturup birbirine baglayan "kurulum" sinifi.
 * Observer'larin yayinciya abone edildigi yer burasidir.
 */
public class AppContext {

    private final OrderEventPublisher orderEvents = new OrderEventPublisher();

    private final AuthService authService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final NotificationService notificationService;
    private final CheckoutFacade checkoutFacade;

    public AppContext() {
        // Singleton'i ilk kez burada cagirarak veritabanini hazirliyoruz
        DatabaseConnection.getInstance();

        UserDao userDao = new UserDao();
        CategoryDao categoryDao = new CategoryDao();
        ProductDao productDao = new ProductDao();
        CartDao cartDao = new CartDao();
        OrderDao orderDao = new OrderDao();
        NotificationDao notificationDao = new NotificationDao();

        // OBSERVER: abonelikler
        orderEvents.subscribe(new StatusHistoryObserver(orderDao));
        orderEvents.subscribe(new StockRestoreObserver(productDao, orderDao));
        orderEvents.subscribe(new PaymentRefundObserver(orderDao));
        orderEvents.subscribe(new CustomerNotificationObserver(notificationDao));
        orderEvents.subscribe(new LowStockAlertObserver(productDao, userDao, notificationDao));

        authService = new AuthService(userDao);
        categoryService = new CategoryService(categoryDao);
        productService = new ProductService(productDao, categoryDao);
        cartService = new CartService(cartDao, productDao);
        orderService = new OrderService(orderDao, orderEvents);
        notificationService = new NotificationService(notificationDao);
        checkoutFacade = new CheckoutFacade(cartDao, productDao, orderDao, orderEvents);
    }

    public OrderEventPublisher getOrderEvents() { return orderEvents; }
    public AuthService getAuthService() { return authService; }
    public CategoryService getCategoryService() { return categoryService; }
    public ProductService getProductService() { return productService; }
    public CartService getCartService() { return cartService; }
    public OrderService getOrderService() { return orderService; }
    public NotificationService getNotificationService() { return notificationService; }
    public CheckoutFacade getCheckoutFacade() { return checkoutFacade; }
}
