package com.rk.aiforjavadeveloper.transaction.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import com.rk.aiforjavadeveloper.transaction.exception.ExplanationGenerationException;
import com.rk.aiforjavadeveloper.transaction.exception.InvalidTransactionException;
import com.rk.aiforjavadeveloper.transaction.exception.SampleNotFoundException;
import com.rk.aiforjavadeveloper.transaction.model.Narrative;
import com.rk.aiforjavadeveloper.transaction.model.TransactionExplanation;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.model.TransactionStatus;
import com.rk.aiforjavadeveloper.transaction.repository.impl.InMemorySampleRepository;
import com.rk.aiforjavadeveloper.transaction.service.impl.TransactionServiceImpl;

class TransactionServiceImplTest {

    private ChatClient chatClient;
    private TransactionServiceImpl service;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        service = new TransactionServiceImpl(chatClient, new TransactionValidator(),
                new TransactionDecoder(), new InMemorySampleRepository());
    }

    private void llmReturns(Narrative n) {
        when(chatClient.prompt().user(anyString()).call().entity(Narrative.class)).thenReturn(n);
    }

    @Test
    void combinesDecodedFactsWithNarrative() {
        llmReturns(new Narrative("Declined for low funds.", "Use another card."));
        TransactionExplanation e = service.explainSample("insufficient-funds");
        assertEquals(TransactionStatus.DECLINED, e.status());
        assertEquals("INR 500.00", e.amount());
        assertEquals("Declined for low funds.", e.summary());
        assertEquals("Use another card.", e.recommendedAction());
    }

    @Test
    void invalidRequestNeverCallsModel() {
        TransactionRequest bad = new TransactionRequest("x", null, null, null, null, null, null, null, null,
                null, null, null);
        assertThrows(InvalidTransactionException.class, () -> service.explain(bad));
    }

    @Test
    void unknownSample() {
        assertThrows(SampleNotFoundException.class, () -> service.explainSample("nope"));
    }

    @Test
    void modelFailureBecomesExplanationGenerationException() {
        when(chatClient.prompt().user(anyString()).call().entity(Narrative.class))
                .thenThrow(new RuntimeException("connection refused"));
        assertThrows(ExplanationGenerationException.class, () -> service.explainSample("reversal"));
    }

    @Test
    void incompleteModelOutputIsRejected() {
        llmReturns(new Narrative("", null));
        assertThrows(ExplanationGenerationException.class, () -> service.explainSample("reversal"));
    }

    @Test
    void samplesAreMasked() {
        assertTrue(service.listSamples().values().stream().allMatch(r -> r.pan().contains("*")));
    }
}
