package com.eticaret.util;

import com.eticaret.exception.BusinessException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Tarihler SQLite'ta "yyyy-MM-dd HH:mm:ss" formatinda metin olarak saklanir. */
public final class DateUtil {

    public static final DateTimeFormatter DB_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private DateUtil() {
    }

    public static String nowAsString() {
        return LocalDateTime.now().format(DB_FORMAT);
    }

    public static String toDb(LocalDateTime dateTime) {
        return dateTime.format(DB_FORMAT);
    }

    public static LocalDateTime fromDb(String value) {
        return value == null ? null : LocalDateTime.parse(value, DB_FORMAT);
    }

    public static String display(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DISPLAY_FORMAT);
    }

    /** Kullanicinin "yyyy-MM-dd" formatinda girdigi tarihi cozer; bossa null doner. */
    public static LocalDate parseUserDate(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new BusinessException(fieldName + " 'yyyy-AA-gg' formatında olmalıdır (örn. 2026-12-15).");
        }
    }
}
