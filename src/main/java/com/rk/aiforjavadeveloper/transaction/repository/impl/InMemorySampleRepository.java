package com.rk.aiforjavadeveloper.transaction.repository.impl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.repository.SampleRepository;

/** Keeps the five fictional sample transactions in memory. */
@Repository
public class InMemorySampleRepository implements SampleRepository {

    private final Map<String, TransactionRequest> samples;

    public InMemorySampleRepository() {
        Map<String, TransactionRequest> m = new LinkedHashMap<>();
        m.put("approved-purchase", new TransactionRequest(
                "0210", "4111111111111111", "000000", "000000129900", "1212143005", "654321",
                "5942", "00", "TERM0002", "MERCH000000456", "Amazon US", "840"));
        m.put("insufficient-funds", new TransactionRequest(
                "0210", "4111111111111111", "000000", "000000050000", "1212143005", "123456",
                "5411", "51", "TERM0001", "MERCH000000123", "Reliance Fresh Mumbai", "356"));
        m.put("do-not-honor", new TransactionRequest(
                "0210", "5454545454545454", "000000", "000000999900", "1212151200", "222333",
                "5732", "05", "TERM0003", "MERCH000000789", "Croma Electronics Delhi", "356"));
        m.put("atm-withdrawal", new TransactionRequest(
                "0210", "4000056655665556", "010000", "000000200000", "1212180045", "445566",
                "6011", "00", "ATM00017", "BANK000000001", "City Bank ATM Pune", "356"));
        m.put("reversal", new TransactionRequest(
                "0420", "4111111111111111", "000000", "000000050000", "1212143110", "123456",
                "5411", "00", "TERM0001", "MERCH000000123", "Reliance Fresh Mumbai", "356"));
        this.samples = Collections.unmodifiableMap(m);
    }

    @Override
    public Map<String, TransactionRequest> findAll() {
        return samples;
    }

    @Override
    public Optional<TransactionRequest> findByName(String name) {
        return Optional.ofNullable(samples.get(name));
    }
}
