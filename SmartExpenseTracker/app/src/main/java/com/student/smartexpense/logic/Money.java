package com.student.smartexpense.logic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Converts between typed text and whole paisa. */
public final class Money {
    private static final BigDecimal MAX = new BigDecimal("1000000000");

    private Money() { }

    /** Returns paisa, or -1 if the text is not a valid positive amount. */
    public static long parse(String text) {
        if (text == null) return -1;
        try {
            BigDecimal value = new BigDecimal(text.trim().replace(",", ""));
            if (value.signum() <= 0 || value.compareTo(MAX) > 0) return -1;
            long minor = value.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
            return minor > 0 ? minor : -1;
        } catch (NumberFormatException | ArithmeticException e) {
            return -1;
        }
    }

    public static String format(long minor) {
        return String.format(Locale.US, "Rs %,.2f", minor / 100.0);
    }

    /** Plain form used to pre-fill input fields. */
    public static String plain(long minor) {
        return BigDecimal.valueOf(minor, 2).toPlainString();
    }
}
