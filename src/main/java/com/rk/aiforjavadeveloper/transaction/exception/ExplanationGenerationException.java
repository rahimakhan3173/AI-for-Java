package com.rk.aiforjavadeveloper.transaction.exception;

/** The language model failed or returned unusable output (maps to HTTP 503). */
public class ExplanationGenerationException extends TransactionException {

    public ExplanationGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ExplanationGenerationException(String message) {
        super(message);
    }
}
