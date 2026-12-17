package com.eticaret.model;

public enum Role {
    CUSTOMER("Müşteri"),
    ADMIN("Yönetici");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
