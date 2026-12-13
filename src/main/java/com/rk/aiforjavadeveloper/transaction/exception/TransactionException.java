package com.rk.aiforjavadeveloper.transaction.exception;

/** Base type for all errors raised by the transaction explainer. */
public abstract class TransactionException extends RuntimeException {

    protected TransactionException(String message) {
        super(message);
    }

    protected TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
