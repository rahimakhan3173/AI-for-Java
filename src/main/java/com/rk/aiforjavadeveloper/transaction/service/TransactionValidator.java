package com.rk.aiforjavadeveloper.transaction.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.rk.aiforjavadeveloper.transaction.exception.InvalidTransactionException;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;

/** Checks an incoming transaction and reports every problem at once. */
@Component
public class TransactionValidator {

    public void validate(TransactionRequest r) {
        if (r == null) {
            throw new InvalidTransactionException(List.of("Request body is required"));
        }
        List<String> errors = new ArrayList<>();
        if (r.mti() == null || !r.mti().matches("[0-9]{4}")) {
            errors.add("mti is required and must be 4 digits, e.g. 0210");
        }
        if (r.amount() != null && !r.amount().matches("[0-9]{1,12}")) {
            errors.add("amount must be 1-12 digits in minor units, e.g. 000000050000");
        }
        if (r.responseCode() != null && !r.responseCode().matches("[0-9A-Za-z]{2}")) {
            errors.add("responseCode must be 2 characters, e.g. 00");
        }
        if (r.pan() != null && !r.pan().matches("[0-9*]{12,19}")) {
            errors.add("pan must be 12-19 digits (or masked with *)");
        }
        if (r.currency() != null && !r.currency().matches("[0-9]{3}")) {
            errors.add("currency must be a 3-digit numeric ISO 4217 code, e.g. 356");
        }
        if (!errors.isEmpty()) {
            throw new InvalidTransactionException(errors);
        }
    }
}
