package com.rk.aiforjavadeveloper.transaction.model;

/**
 * A decoded ISO 8583 transaction in JSON form. Only {@code mti} is mandatory.
 */
public record TransactionRequest(
        String mti,                  // MTI, e.g. 0210
        String pan,                  // DE 2
        String processingCode,       // DE 3
        String amount,               // DE 4, minor units, e.g. 000000050000
        String transmissionDateTime, // DE 7, MMDDhhmmss
        String stan,                 // DE 11
        String merchantCategoryCode, // DE 18
        String responseCode,         // DE 39
        String terminalId,           // DE 41
        String merchantId,           // DE 42
        String merchantName,         // DE 43
        String currency              // DE 49, numeric ISO 4217
) {}
