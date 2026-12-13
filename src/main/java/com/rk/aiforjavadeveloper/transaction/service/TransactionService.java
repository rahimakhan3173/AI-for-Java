package com.rk.aiforjavadeveloper.transaction.service;

import java.util.Map;

import com.rk.aiforjavadeveloper.transaction.model.TransactionExplanation;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;

public interface TransactionService {

    /** Validates, decodes and explains a transaction. */
    TransactionExplanation explain(TransactionRequest request);

    /** Explains one of the built-in samples. */
    TransactionExplanation explainSample(String name);

    /** The built-in samples with card numbers masked. */
    Map<String, TransactionRequest> listSamples();
}
