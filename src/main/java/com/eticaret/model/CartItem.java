package com.eticaret.model;

import java.math.BigDecimal;

/** Sepetteki bir satir. Urun bilgileri (ad, fiyat, stok) guncel urunden okunur. */
public class CartItem {

    private int id;
    private int customerId;
    private int productId;
    private String productName;
    private BigDecimal unitPrice;
    private int availableStock;
    private boolean productActive;
    private int quantity;

    /** Satir toplami sistem tarafindan hesaplanir (birim fiyat x adet). */
    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public int getAvailableStock() { return availableStock; }
    public void setAvailableStock(int availableStock) { this.availableStock = availableStock; }
    public boolean isProductActive() { return productActive; }
    public void setProductActive(boolean productActive) { this.productActive = productActive; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
