package com.eticaret.util;

import com.eticaret.exception.BusinessException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Ortak dogrulama kurallari. Hata durumunda kullaniciya gosterilecek mesajla BusinessException firlatir. */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_]{3,30}$");
    private static final Pattern PHONE = Pattern.compile("^0?5\\d{9}$");

    private Validator() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(fieldName + " boş bırakılamaz.");
        }
        return value.trim();
    }

    public static String requireUsername(String value) {
        String v = requireText(value, "Kullanıcı adı");
        if (!USERNAME.matcher(v).matches()) {
            throw new BusinessException("Kullanıcı adı 3-30 karakter olmalı; yalnızca harf, rakam ve _ içerebilir.");
        }
        return v;
    }

    public static String requireEmail(String value) {
        String v = requireText(value, "E-posta");
        if (!EMAIL.matcher(v).matches()) {
            throw new BusinessException("Geçerli bir e-posta adresi giriniz.");
        }
        return v.toLowerCase();
    }

    public static String optionalPhone(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String digits = value.replaceAll("[\\s()-]", "");
        if (!PHONE.matcher(digits).matches()) {
            throw new BusinessException("Telefon numarası 05XXXXXXXXX formatında olmalıdır.");
        }
        return digits.startsWith("0") ? digits : "0" + digits;
    }

    public static void requirePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new BusinessException("Şifre en az 6 karakter olmalıdır.");
        }
    }

    public static BigDecimal parsePositiveMoney(String text, String fieldName) {
        BigDecimal value = parseMoney(text, fieldName);
        if (value == null || value.signum() <= 0) {
            throw new BusinessException(fieldName + " sıfırdan büyük olmalıdır.");
        }
        return value;
    }

    /** Bos metin icin null doner (ornegin fiyat araligi filtresinde opsiyonel alanlar). */
    public static BigDecimal parseMoney(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text.trim().replace(',', '.'));
            if (value.signum() < 0) {
                throw new BusinessException(fieldName + " negatif olamaz.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BusinessException(fieldName + " geçerli bir sayı olmalıdır.");
        }
    }

    public static int parseNonNegativeInt(String text, String fieldName) {
        try {
            int value = Integer.parseInt(requireText(text, fieldName));
            if (value < 0) {
                throw new BusinessException(fieldName + " negatif olamaz.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BusinessException(fieldName + " tam sayı olmalıdır.");
        }
    }
}
