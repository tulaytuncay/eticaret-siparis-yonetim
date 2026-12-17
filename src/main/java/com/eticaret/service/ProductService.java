package com.eticaret.service;

import com.eticaret.dao.CategoryDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.Product;
import com.eticaret.model.User;
import com.eticaret.util.Validator;

import java.math.BigDecimal;
import java.util.List;

/** Urun CRUD, arama, aktif/pasif ve stok islemleri. */
public class ProductService {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public ProductService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    /** Musteri aramasi: yalnizca AKTIF urunler listelenir. */
    public List<Product> searchForCustomer(String name, Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        validatePriceRange(minPrice, maxPrice);
        return productDao.search(name, categoryId, minPrice, maxPrice, true);
    }

    /** Yonetici aramasi: pasif urunler de gorunur. */
    public List<Product> searchForAdmin(User actor, String name, Integer categoryId) {
        AuthorizationGuard.requireAdmin(actor);
        return productDao.search(name, categoryId, null, null, false);
    }

    public Product getById(int id) {
        return productDao.findById(id).orElseThrow(() -> new BusinessException("Ürün bulunamadı."));
    }

    public Product create(User actor, String name, String description, BigDecimal price, int stock, Integer categoryId, boolean active) {
        AuthorizationGuard.requireAdmin(actor);
        Product p = new Product();
        fill(p, name, description, price, stock, categoryId, active);
        productDao.insert(p);
        return p;
    }

    public void update(User actor, int id, String name, String description, BigDecimal price, int stock, Integer categoryId, boolean active) {
        AuthorizationGuard.requireAdmin(actor);
        Product p = getById(id);
        fill(p, name, description, price, stock, categoryId, active);
        productDao.update(p);
    }

    /**
     * Is kurali: gecmis siparislerde yer alan urun silinmez (siparis kayitlari bozulmasin).
     * Bunun yerine yonetici urunu PASIF yapar; pasif urun musterilere gorunmez.
     */
    public void delete(User actor, int id) {
        AuthorizationGuard.requireAdmin(actor);
        if (productDao.isUsedInOrders(id)) {
            throw new BusinessException("Bu ürün geçmiş siparişlerde yer aldığı için silinemez. Bunun yerine pasif yapabilirsiniz.");
        }
        if (!productDao.deleteById(id)) {
            throw new BusinessException("Ürün bulunamadı.");
        }
    }

    public void setActive(User actor, int id, boolean active) {
        AuthorizationGuard.requireAdmin(actor);
        getById(id);
        productDao.setActive(id, active);
    }

    public void updateStock(User actor, int id, int newStock) {
        AuthorizationGuard.requireAdmin(actor);
        if (newStock < 0) {
            throw new BusinessException("Stok miktarı negatif olamaz.");
        }
        getById(id);
        productDao.setStock(id, newStock);
    }

    private void fill(Product p, String name, String description, BigDecimal price, int stock, Integer categoryId, boolean active) {
        p.setName(Validator.requireText(name, "Ürün adı"));
        if (price == null || price.signum() <= 0) {
            throw new BusinessException("Fiyat sıfırdan büyük olmalıdır.");
        }
        if (stock < 0) {
            throw new BusinessException("Stok miktarı negatif olamaz.");
        }
        if (categoryId == null || categoryDao.findById(categoryId).isEmpty()) {
            throw new BusinessException("Geçerli bir kategori seçiniz.");
        }
        p.setDescription(description == null ? null : description.trim());
        p.setPrice(price);
        p.setStock(stock);
        p.setCategoryId(categoryId);
        p.setActive(active);
    }

    private void validatePriceRange(BigDecimal min, BigDecimal max) {
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new BusinessException("En düşük fiyat, en yüksek fiyattan büyük olamaz.");
        }
    }
}
