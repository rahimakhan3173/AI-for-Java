package com.rk.aiforjavadeveloper.transaction.model;

import java.util.List;

/** Facts worked out deterministically in code from a {@link TransactionRequest}. */
public record DecodedTransaction(
        String transactionType,
        String amount,
        TransactionStatus status,
        String reason,
        List<FieldMeaning> fields) {}
