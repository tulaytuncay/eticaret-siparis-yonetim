package com.eticaret.ui.customer;

import com.eticaret.config.AppContext;
import com.eticaret.model.Customer;
import com.eticaret.ui.common.BaseMainFrame;

/** Musteri ana penceresi. Yonetim sekmeleri burada YOKTUR (rol bazli ekran kisitlamasi). */
public class CustomerFrame extends BaseMainFrame {

    public CustomerFrame(AppContext ctx, Customer customer) {
        super(ctx, customer);
        tabs.addTab("Ürünler", new ProductBrowserPanel(ctx, customer));
        tabs.addTab("Sepetim", new CartPanel(ctx, customer));
        tabs.addTab("Siparişlerim", new MyOrdersPanel(ctx, customer));
        addNotificationAndProfileTabs();
    }
}
