package com.rk.aiforjavadeveloper.transaction.util;

/** Masks a card number so the full PAN never reaches the model or the response. */
public final class PanMasker {

    private PanMasker() {}

    /** Keeps the first 6 and last 4 digits, e.g. 4111111111111111 -> 411111******1111. */
    public static String mask(String pan) {
        if (pan == null || pan.isBlank()) {
            return null;
        }
        String digits = pan.replaceAll("[^0-9*]", "");
        if (digits.length() < 13) {
            return "*".repeat(digits.length());
        }
        int stars = digits.length() - 10;
        return digits.substring(0, 6) + "*".repeat(stars) + digits.substring(digits.length() - 4);
    }
}
