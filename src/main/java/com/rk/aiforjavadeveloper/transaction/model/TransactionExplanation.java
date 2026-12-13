package com.rk.aiforjavadeveloper.transaction.model;

import java.util.List;

/** The typed result returned by the endpoint. */
public record TransactionExplanation(
        String summary,
        String transactionType,
        String amount,
        TransactionStatus status,
        String reason,
        List<FieldMeaning> fields,
        String recommendedAction
) {}
