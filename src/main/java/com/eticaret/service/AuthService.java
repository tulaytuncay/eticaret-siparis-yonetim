package com.eticaret.service;

import com.eticaret.dao.UserDao;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.Customer;
import com.eticaret.model.User;
import com.eticaret.pattern.factory.UserFactory;
import com.eticaret.util.PasswordHasher;
import com.eticaret.util.Validator;

/** Kayit, giris, profil guncelleme ve sifre degistirme islemleri. */
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /** Yeni musteri kaydi (Create). Yonetici hesabi kayit ekranindan olusturulamaz. */
    public Customer registerCustomer(String username, String email, String password, String passwordAgain,
                                     String fullName, String phone, String address) {
        String u = Validator.requireUsername(username);
        String e = Validator.requireEmail(email);
        String name = Validator.requireText(fullName, "Ad soyad");
        String p = Validator.optionalPhone(phone);
        Validator.requirePassword(password);
        if (!password.equals(passwordAgain)) {
            throw new BusinessException("Şifreler eşleşmiyor.");
        }
        if (userDao.existsByUsername(u, 0)) {
            throw new BusinessException("Bu kullanıcı adı zaten kullanılıyor.");
        }
        if (userDao.existsByEmail(e, 0)) {
            throw new BusinessException("Bu e-posta adresiyle kayıtlı bir hesap var.");
        }

        Customer customer = UserFactory.createCustomer(u, e, name, p, address == null ? null : address.trim());
        String salt = PasswordHasher.newSalt();
        customer.setSalt(salt);
        customer.setPasswordHash(PasswordHasher.hash(password, salt));
        userDao.insert(customer);
        return customer;
    }

    /** Kullanici adi veya e-posta + sifre ile giris. Donen nesne Customer ya da Admin'dir. */
    public User login(String login, String password) {
        Validator.requireText(login, "Kullanıcı adı / e-posta");
        Validator.requireText(password, "Şifre");
        User user = userDao.findByUsernameOrEmail(login.trim())
                .orElseThrow(() -> new BusinessException("Kullanıcı adı/e-posta veya şifre hatalı."));
        if (!PasswordHasher.matches(password, user.getSalt(), user.getPasswordHash())) {
            // Guvenlik: hangisinin hatali oldugunu soylemiyoruz
            throw new BusinessException("Kullanıcı adı/e-posta veya şifre hatalı.");
        }
        return user;
    }

    /** Profil guncelleme (Update). Kullanici yalnizca kendi profilini gunceller. */
    public void updateProfile(User user, String fullName, String email, String phone, String address) {
        String name = Validator.requireText(fullName, "Ad soyad");
        String e = Validator.requireEmail(email);
        String p = Validator.optionalPhone(phone);
        if (userDao.existsByEmail(e, user.getId())) {
            throw new BusinessException("Bu e-posta adresi başka bir hesapta kullanılıyor.");
        }
        user.setFullName(name);
        user.setEmail(e);
        user.setPhone(p);
        if (user instanceof Customer c) {
            c.setAddress(address == null ? null : address.trim());
        }
        userDao.updateProfile(user);
    }

    public void changePassword(User user, String currentPassword, String newPassword, String newPasswordAgain) {
        if (!PasswordHasher.matches(currentPassword, user.getSalt(), user.getPasswordHash())) {
            throw new BusinessException("Mevcut şifre hatalı.");
        }
        Validator.requirePassword(newPassword);
        if (!newPassword.equals(newPasswordAgain)) {
            throw new BusinessException("Yeni şifreler eşleşmiyor.");
        }
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(newPassword, salt);
        userDao.updatePassword(user.getId(), hash, salt);
        user.setSalt(salt);
        user.setPasswordHash(hash);
    }
}
