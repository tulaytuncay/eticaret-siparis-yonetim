package com.eticaret.exception;

/**
 * Is kurali ihlallerinde firlatilir (yetersiz stok, gecersiz durum gecisi, bos alan vb.).
 * Arayuz bu hatayi yakalayip kullaniciya anlasilir bir uyari mesaji olarak gosterir.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
