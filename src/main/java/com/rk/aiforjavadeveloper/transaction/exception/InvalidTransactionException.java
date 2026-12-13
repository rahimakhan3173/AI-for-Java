package com.rk.aiforjavadeveloper.transaction.exception;

import java.util.List;

/** The incoming transaction failed validation (maps to HTTP 400). */
public class InvalidTransactionException extends TransactionException {

    private final List<String> details;

    public InvalidTransactionException(List<String> details) {
        super("Invalid transaction: " + String.join("; ", details));
        this.details = List.copyOf(details);
    }

    public List<String> getDetails() {
        return details;
    }
}
