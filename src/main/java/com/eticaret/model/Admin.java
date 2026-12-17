package com.eticaret.model;

/** User'in somut alt sinifi: urun, kategori, stok ve siparisleri yoneten yonetici. */
public class Admin extends User {

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public boolean canManageStore() {
        return true;
    }

    @Override
    public String getHomeScreenTitle() {
        return "Yönetim Paneli";
    }
}
