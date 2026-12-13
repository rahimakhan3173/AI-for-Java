package com.rk.aiforjavadeveloper.transaction.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

/** Builds the ChatClient used by the transaction explainer, with its system prompt loaded from the classpath. */
@Configuration
public class TransactionChatConfig {

    public static final String TRANSACTION_CHAT_CLIENT = "transactionChatClient";

    @Bean(TRANSACTION_CHAT_CLIENT)
    public ChatClient transactionChatClient(ChatClient.Builder builder,
            @Value("classpath:prompts/transaction-system.txt") Resource systemPrompt) {
        try {
            return builder.defaultSystem(systemPrompt.getContentAsString(StandardCharsets.UTF_8)).build();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read system prompt " + systemPrompt, e);
        }
    }
}
