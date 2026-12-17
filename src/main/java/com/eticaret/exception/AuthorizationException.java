package com.eticaret.exception;

/** Kullanicinin rolune uygun olmayan bir isleme girismesi durumunda firlatilir. */
public class AuthorizationException extends BusinessException {
    public AuthorizationException(String message) {
        super(message);
    }
}
