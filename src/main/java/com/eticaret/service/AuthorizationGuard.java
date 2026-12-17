package com.eticaret.service;

import com.eticaret.exception.AuthorizationException;
import com.eticaret.model.Customer;
import com.eticaret.model.User;

/**
 * Rol bazli yetkilendirme kontrolleri. Arayuzde butonlari gizlemek TEK BASINA yeterli degildir;
 * servis katmani da her islemde yetkiyi tekrar kontrol eder (savunma derinligi).
 */
public final class AuthorizationGuard {

    private AuthorizationGuard() {
    }

    public static void requireLoggedIn(User user) {
        if (user == null) {
            throw new AuthorizationException("Bu işlem için giriş yapmalısınız.");
        }
    }

    public static void requireAdmin(User user) {
        requireLoggedIn(user);
        if (!user.canManageStore()) {
            throw new AuthorizationException("Bu işlem yalnızca yöneticiler tarafından yapılabilir.");
        }
    }

    public static Customer requireCustomer(User user) {
        requireLoggedIn(user);
        if (!(user instanceof Customer customer)) {
            throw new AuthorizationException("Bu işlem yalnızca müşteriler tarafından yapılabilir.");
        }
        return customer;
    }

    /** Musteri yalnizca kendine ait kayda erisebilir; yonetici hepsine. */
    public static void requireOwnerOrAdmin(User user, int ownerId) {
        requireLoggedIn(user);
        if (!user.canManageStore() && user.getId() != ownerId) {
            throw new AuthorizationException("Bu kayda erişim yetkiniz yok.");
        }
    }
}
