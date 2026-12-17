package com.eticaret.service;

import com.eticaret.dao.CartDao;
import com.eticaret.dao.ProductDao;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.CartItem;
import com.eticaret.model.Customer;
import com.eticaret.model.Product;
import com.eticaret.model.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Sepet islemleri. Sepet veritabaninda tutulur; uygulama kapatilip acilinca kaybolmaz. */
public class CartService {

    private final CartDao cartDao;
    private final ProductDao productDao;

    public CartService(CartDao cartDao, ProductDao productDao) {
        this.cartDao = cartDao;
        this.productDao = productDao;
    }

    public List<CartItem> getCart(User user) {
        Customer c = AuthorizationGuard.requireCustomer(user);
        return cartDao.findByCustomer(c.getId());
    }

    /** Sepet toplami SISTEM tarafindan hesaplanir. */
    public BigDecimal calculateTotal(List<CartItem> items) {
        return items.stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addToCart(User user, int productId, int quantity) {
        Customer c = AuthorizationGuard.requireCustomer(user);
        if (quantity <= 0) {
            throw new BusinessException("Adet en az 1 olmalıdır.");
        }
        Product p = productDao.findById(productId).orElseThrow(() -> new BusinessException("Ürün bulunamadı."));
        if (!p.isActive()) {
            throw new BusinessException("Bu ürün şu anda satışta değil.");
        }
        Optional<CartItem> existing = cartDao.findItem(c.getId(), productId);
        int newQty = existing.map(CartItem::getQuantity).orElse(0) + quantity;
        if (newQty > p.getStock()) {
            throw new BusinessException("Yetersiz stok. '" + p.getName() + "' için en fazla " + p.getStock()
                    + " adet alabilirsiniz" + (existing.isPresent() ? " (sepetinizde zaten " + existing.get().getQuantity() + " adet var)." : "."));
        }
        if (existing.isPresent()) {
            cartDao.updateQuantity(existing.get().getId(), newQty);
        } else {
            cartDao.insert(c.getId(), productId, newQty);
        }
    }

    public void updateQuantity(User user, int cartItemId, int quantity) {
        Customer c = AuthorizationGuard.requireCustomer(user);
        CartItem item = cartDao.findById(cartItemId)
                .filter(i -> i.getCustomerId() == c.getId())
                .orElseThrow(() -> new BusinessException("Sepet kalemi bulunamadı."));
        if (quantity <= 0) {
            throw new BusinessException("Adet en az 1 olmalıdır. Ürünü kaldırmak için 'Sepetten Çıkar' kullanın.");
        }
        if (quantity > item.getAvailableStock()) {
            throw new BusinessException("Yetersiz stok. En fazla " + item.getAvailableStock() + " adet seçebilirsiniz.");
        }
        cartDao.updateQuantity(cartItemId, quantity);
    }

    public void removeItem(User user, int cartItemId) {
        Customer c = AuthorizationGuard.requireCustomer(user);
        if (!cartDao.delete(cartItemId, c.getId())) {
            throw new BusinessException("Sepet kalemi bulunamadı.");
        }
    }
}
