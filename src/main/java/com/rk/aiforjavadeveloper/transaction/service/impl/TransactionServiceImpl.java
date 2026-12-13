package com.rk.aiforjavadeveloper.transaction.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.rk.aiforjavadeveloper.transaction.config.TransactionChatConfig;
import com.rk.aiforjavadeveloper.transaction.exception.ExplanationGenerationException;
import com.rk.aiforjavadeveloper.transaction.exception.SampleNotFoundException;
import com.rk.aiforjavadeveloper.transaction.model.DecodedTransaction;
import com.rk.aiforjavadeveloper.transaction.model.Narrative;
import com.rk.aiforjavadeveloper.transaction.model.TransactionExplanation;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.repository.SampleRepository;
import com.rk.aiforjavadeveloper.transaction.service.TransactionDecoder;
import com.rk.aiforjavadeveloper.transaction.service.TransactionService;
import com.rk.aiforjavadeveloper.transaction.service.TransactionValidator;
import com.rk.aiforjavadeveloper.transaction.util.PanMasker;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final ChatClient chatClient;
    private final TransactionValidator validator;
    private final TransactionDecoder decoder;
    private final SampleRepository sampleRepository;

    public TransactionServiceImpl(@Qualifier(TransactionChatConfig.TRANSACTION_CHAT_CLIENT) ChatClient chatClient,
                                  TransactionValidator validator,
                                  TransactionDecoder decoder,
                                  SampleRepository sampleRepository) {
        this.chatClient = chatClient;
        this.validator = validator;
        this.decoder = decoder;
        this.sampleRepository = sampleRepository;
    }

    @Override
    public TransactionExplanation explain(TransactionRequest request) {
        validator.validate(request);
        DecodedTransaction decoded = decoder.decode(request);
        Narrative narrative = narrate(request, decoded);

        return new TransactionExplanation(
                narrative.summary(),
                decoded.transactionType(),
                decoded.amount(),
                decoded.status(),
                decoded.reason(),
                decoded.fields(),
                narrative.recommendedAction());
    }

    @Override
    public TransactionExplanation explainSample(String name) {
        return explain(sampleRepository.findByName(name).orElseThrow(() -> new SampleNotFoundException(name)));
    }

    @Override
    public Map<String, TransactionRequest> listSamples() {
        Map<String, TransactionRequest> masked = new LinkedHashMap<>();
        sampleRepository.findAll().forEach((name, r) -> masked.put(name, new TransactionRequest(
                r.mti(), PanMasker.mask(r.pan()), r.processingCode(), r.amount(), r.transmissionDateTime(),
                r.stan(), r.merchantCategoryCode(), r.responseCode(), r.terminalId(), r.merchantId(),
                r.merchantName(), r.currency())));
        return masked;
    }

    private Narrative narrate(TransactionRequest request, DecodedTransaction decoded) {
        Narrative narrative;
        try {
            narrative = chatClient.prompt()
                    .user(facts(request, decoded))
                    .call()
                    .entity(Narrative.class);
        } catch (RuntimeException e) {
            log.warn("LLM call failed: {}", e.toString());
            throw new ExplanationGenerationException("Language model call failed", e);
        }
        if (narrative == null || isBlank(narrative.summary()) || isBlank(narrative.recommendedAction())) {
            throw new ExplanationGenerationException("Language model returned an incomplete explanation");
        }
        return narrative;
    }

    /** Only masked, decoded data is sent to the model. */
    private static String facts(TransactionRequest r, DecodedTransaction d) {
        return "Type: " + d.transactionType()
                + " | Amount: " + (d.amount() != null ? d.amount() : "not provided")
                + " | Status: " + d.status()
                + " | Reason: " + d.reason()
                + " | Merchant: " + (r.merchantName() != null ? r.merchantName() : "not provided")
                + " | Card: " + (r.pan() != null ? PanMasker.mask(r.pan()) : "not provided");
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
