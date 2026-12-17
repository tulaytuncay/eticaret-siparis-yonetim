package com.eticaret.model;

import java.time.LocalDateTime;

/**
 * ABSTRACT CLASS #1: User
 *
 * Musteri ve yoneticinin ORTAK ozellikleri (kullanici adi, e-posta, sifre ozeti, ad soyad, telefon)
 * ve ORTAK davranislari (sifre kontrolu icin gerekli alanlar, gorunen ad) burada bir kez tanimlanir.
 * Role ozgu davranislar ise abstract metotlarla alt siniflara birakilir:
 *   - getRole()          : kullanicinin rolu
 *   - canManageStore()   : yonetim ekranlarina erisebilir mi? (rol bazli yetkilendirmenin temeli)
 *   - getHomeScreenTitle(): giris sonrasi acilan ekranin basligi
 *
 * "Sadece bir User" diye bir sey olamayacagi icin sinif abstract'tir: new User() yapilamaz,
 * her kullanici ya Customer ya da Admin'dir. Nesneyi olusturma isi UserFactory'dedir.
 */
public abstract class User {

    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String salt;
    private String fullName;
    private String phone;
    private LocalDateTime createdAt;

    public abstract Role getRole();

    public abstract boolean canManageStore();

    public abstract String getHomeScreenTitle();

    /** Ortak davranis: tum kullanicilar icin ayni sekilde calisir. */
    public String getDisplayName() {
        return fullName + " (" + getRole().getLabel() + ")";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
