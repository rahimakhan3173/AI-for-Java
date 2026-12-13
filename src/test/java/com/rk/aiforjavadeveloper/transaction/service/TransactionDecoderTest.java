package com.rk.aiforjavadeveloper.transaction.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.rk.aiforjavadeveloper.transaction.model.DecodedTransaction;
import com.rk.aiforjavadeveloper.transaction.model.TransactionStatus;
import com.rk.aiforjavadeveloper.transaction.repository.SampleRepository;
import com.rk.aiforjavadeveloper.transaction.repository.impl.InMemorySampleRepository;

class TransactionDecoderTest {

    private final TransactionDecoder decoder = new TransactionDecoder();
    private final SampleRepository samples = new InMemorySampleRepository();

    private DecodedTransaction decode(String name) {
        return decoder.decode(samples.findByName(name).orElseThrow());
    }

    @Test
    void approvedPurchase() {
        DecodedTransaction d = decode("approved-purchase");
        assertEquals(TransactionStatus.APPROVED, d.status());
        assertEquals("USD 1299.00", d.amount());
        assertEquals("Purchase", d.transactionType());
    }

    @Test
    void insufficientFunds() {
        DecodedTransaction d = decode("insufficient-funds");
        assertEquals(TransactionStatus.DECLINED, d.status());
        assertEquals("INR 500.00", d.amount());
        assertTrue(d.reason().contains("Insufficient funds"));
    }

    @Test
    void doNotHonor() {
        DecodedTransaction d = decode("do-not-honor");
        assertEquals(TransactionStatus.DECLINED, d.status());
        assertTrue(d.reason().contains("Do not honor"));
    }

    @Test
    void atmWithdrawal() {
        DecodedTransaction d = decode("atm-withdrawal");
        assertEquals(TransactionStatus.APPROVED, d.status());
        assertEquals("Cash withdrawal", d.transactionType());
        assertEquals("INR 2000.00", d.amount());
    }

    @Test
    void reversal() {
        assertEquals(TransactionStatus.REVERSED, decode("reversal").status());
    }

    @Test
    void neverExposesFullPan() {
        samples.findAll().values().forEach(r -> decoder.decode(r).fields()
                .forEach(f -> assertFalse(f.field().contains(r.pan()))));
    }
}
