package com.rk.aiforjavadeveloper.transaction.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A decoded ISO 8583 transaction in JSON form. Only {@code mti} is mandatory.
 */
@Schema(description = "A decoded ISO 8583 transaction. Only mti is mandatory.")
public record TransactionRequest(
        @Schema(description = "Message type indicator", example = "0210") String mti,
        @Schema(description = "DE 2: card number (only first 6 and last 4 are ever used)", example = "4111111111111111") String pan,
        @Schema(description = "DE 3: processing code", example = "000000") String processingCode,
        @Schema(description = "DE 4: amount in minor units", example = "000000050000") String amount,
        @Schema(description = "DE 7: MMDDhhmmss", example = "1212143005") String transmissionDateTime,
        @Schema(description = "DE 11: trace number", example = "123456") String stan,
        @Schema(description = "DE 18: merchant category code", example = "5411") String merchantCategoryCode,
        @Schema(description = "DE 39: response code", example = "51") String responseCode,
        @Schema(description = "DE 41: terminal id", example = "TERM0001") String terminalId,
        @Schema(description = "DE 42: merchant id", example = "MERCH000000123") String merchantId,
        @Schema(description = "DE 43: merchant name", example = "Reliance Fresh Mumbai") String merchantName,
        @Schema(description = "DE 49: numeric ISO 4217 currency", example = "356") String currency
) {}
