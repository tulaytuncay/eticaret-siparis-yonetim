package com.eticaret.model;

/** User'in somut alt sinifi: alisveris yapan musteri. Musteriye ozgu alan: varsayilan teslimat adresi. */
public class Customer extends User {

    private String address;

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    @Override
    public boolean canManageStore() {
        return false;
    }

    @Override
    public String getHomeScreenTitle() {
        return "Mağaza";
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
