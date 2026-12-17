package com.eticaret.exception;

/** Veritabani (SQL) hatalarini, checked SQLException yerine runtime hata olarak tasir. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
