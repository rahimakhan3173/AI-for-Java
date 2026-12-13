package com.rk.aiforjavadeveloper.transaction.repository;

import java.util.Map;
import java.util.Optional;

import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;

/** Source of the demo transactions. */
public interface SampleRepository {

    /** All samples, keyed by name, in a stable order. */
    Map<String, TransactionRequest> findAll();

    Optional<TransactionRequest> findByName(String name);
}
