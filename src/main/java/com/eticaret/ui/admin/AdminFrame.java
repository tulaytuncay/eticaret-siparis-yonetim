package com.eticaret.ui.admin;

import com.eticaret.config.AppContext;
import com.eticaret.model.User;
import com.eticaret.service.AuthorizationGuard;
import com.eticaret.ui.common.BaseMainFrame;

/** Yonetici ana penceresi. Acilmadan once yetki tekrar kontrol edilir. */
public class AdminFrame extends BaseMainFrame {

    public AdminFrame(AppContext ctx, User admin) {
        super(ctx, admin);
        AuthorizationGuard.requireAdmin(admin);
        tabs.addTab("Siparişler", new OrderManagementPanel(ctx, admin));
        tabs.addTab("Ürünler & Stok", new ProductManagementPanel(ctx, admin));
        tabs.addTab("Kategoriler", new CategoryManagementPanel(ctx, admin));
        addNotificationAndProfileTabs();
    }
}
