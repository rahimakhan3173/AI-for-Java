package com.rk.aiforjavadeveloper.transaction.reference;

import java.math.BigDecimal;
import java.util.Map;

/** Lookup tables for ISO 8583 values. Facts are decoded here in code, never guessed by the model. */
public final class IsoReference {

    private IsoReference() {}

    public static final Map<String, String> RESPONSE_CODES = Map.ofEntries(
            Map.entry("00", "Approved"),
            Map.entry("01", "Refer to card issuer"),
            Map.entry("03", "Invalid merchant"),
            Map.entry("04", "Pick up card"),
            Map.entry("05", "Do not honor"),
            Map.entry("12", "Invalid transaction"),
            Map.entry("13", "Invalid amount"),
            Map.entry("14", "Invalid card number"),
            Map.entry("30", "Format error"),
            Map.entry("41", "Lost card, pick up"),
            Map.entry("43", "Stolen card, pick up"),
            Map.entry("51", "Insufficient funds"),
            Map.entry("54", "Expired card"),
            Map.entry("55", "Incorrect PIN"),
            Map.entry("57", "Transaction not permitted to cardholder"),
            Map.entry("61", "Exceeds withdrawal amount limit"),
            Map.entry("65", "Exceeds withdrawal frequency limit"),
            Map.entry("91", "Issuer or switch inoperative"),
            Map.entry("96", "System malfunction"));

    public static final Map<String, String> MTI_MEANINGS = Map.ofEntries(
            Map.entry("0100", "Authorization request"),
            Map.entry("0110", "Authorization response"),
            Map.entry("0200", "Financial transaction request"),
            Map.entry("0210", "Financial transaction response"),
            Map.entry("0220", "Financial transaction advice"),
            Map.entry("0400", "Reversal request"),
            Map.entry("0410", "Reversal response"),
            Map.entry("0420", "Reversal advice"),
            Map.entry("0430", "Reversal advice response"),
            Map.entry("0800", "Network management request"),
            Map.entry("0810", "Network management response"));

    /** Uses the first two digits of DE 3. */
    public static final Map<String, String> PROCESSING_TYPES = Map.of(
            "00", "Purchase",
            "01", "Cash withdrawal",
            "09", "Purchase with cashback",
            "20", "Refund",
            "30", "Balance inquiry");

    /** Currency code to {alpha code, minor-unit digits}. */
    private record Currency(String alpha, int decimals) {}

    private static final Map<String, Currency> CURRENCIES = Map.of(
            "356", new Currency("INR", 2),
            "840", new Currency("USD", 2),
            "978", new Currency("EUR", 2),
            "826", new Currency("GBP", 2),
            "392", new Currency("JPY", 0));

    public static String responseMeaning(String code) {
        return code == null ? null : RESPONSE_CODES.get(code);
    }

    public static String mtiMeaning(String mti) {
        return MTI_MEANINGS.get(mti);
    }

    public static String processingType(String processingCode) {
        if (processingCode == null || processingCode.length() < 2) {
            return null;
        }
        return PROCESSING_TYPES.get(processingCode.substring(0, 2));
    }

    public static String currencyAlpha(String numeric) {
        Currency c = numeric == null ? null : CURRENCIES.get(numeric);
        return c == null ? null : c.alpha();
    }

    /** Converts minor units (000000050000) and a numeric currency (356) into "INR 500.00". */
    public static String formatAmount(String minorUnits, String currencyNumeric) {
        if (minorUnits == null || minorUnits.isBlank()) {
            return null;
        }
        Currency c = currencyNumeric == null ? null : CURRENCIES.get(currencyNumeric);
        int decimals = c == null ? 2 : c.decimals();
        BigDecimal value = new BigDecimal(minorUnits).movePointLeft(decimals);
        String number = value.setScale(decimals).toPlainString();
        return c == null ? number : c.alpha() + " " + number;
    }
}
