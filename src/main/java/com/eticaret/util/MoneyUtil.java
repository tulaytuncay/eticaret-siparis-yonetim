package com.eticaret.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Para hesaplari double yerine BigDecimal ile yapilir (0.1 + 0.2 != 0.3 sorununu onlemek icin). */
public final class MoneyUtil {

    private static final NumberFormat TL = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("tr-TR"));

    private MoneyUtil() {
    }

    public static BigDecimal of(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal value) {
        return value == null ? "" : TL.format(value);
    }
}
