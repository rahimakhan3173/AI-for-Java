package com.rk.aiforjavadeveloper.transaction.exception;

/** The requested sample does not exist (maps to HTTP 404). */
public class SampleNotFoundException extends TransactionException {

    public SampleNotFoundException(String name) {
        super("Sample not found: " + name);
    }
}
