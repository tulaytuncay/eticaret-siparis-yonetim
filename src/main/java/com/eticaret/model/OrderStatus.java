package com.eticaret.model;

/**
 * Siparis durumlarinin veritabaninda saklanan adlari ve ekranda gorunen etiketleri.
 * DIKKAT: Hangi durumdan hangisine gecilebilecegi burada switch-case ile DEGIL,
 * State deseninde (pattern.state paketi) her durumun kendi sinifinda tanimlanir.
 */
public enum OrderStatus {
    CREATED("Oluşturuldu"),
    CONFIRMED("Onaylandı"),
    PREPARING("Hazırlanıyor"),
    SHIPPED("Kargoya Verildi"),
    DELIVERED("Teslim Edildi"),
    CANCELLED("İptal Edildi");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
