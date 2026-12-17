package com.eticaret.model;

import java.math.BigDecimal;

public class Product {

    private int id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private int categoryId;
    private String categoryName;
    private boolean active = true;

    public boolean isInStock() {
        return stock > 0;
    }

    /** Musteri ekraninda gosterilen stok durumu metni. */
    public String getStockStatusText() {
        if (stock == 0) {
            return "Tükendi";
        }
        return stock < 5 ? "Son " + stock + " adet" : "Stokta (" + stock + ")";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
