package com.rk.aiforjavadeveloper.transaction.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.rk.aiforjavadeveloper.transaction.exception.InvalidTransactionException;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;

class TransactionValidatorTest {

    private final TransactionValidator validator = new TransactionValidator();

    private static TransactionRequest req(String mti, String amount, String rc) {
        return new TransactionRequest(mti, null, null, amount, null, null, null, rc, null, null, null, null);
    }

    @Test
    void nullBodyIsRejected() {
        assertThrows(InvalidTransactionException.class, () -> validator.validate(null));
    }

    @Test
    void collectsAllErrors() {
        InvalidTransactionException e = assertThrows(InvalidTransactionException.class,
                () -> validator.validate(req("21", "abc", "5")));
        assertEquals(3, e.getDetails().size());
    }

    @Test
    void validRequestPasses() {
        validator.validate(req("0210", "000000050000", "51"));
    }
}
