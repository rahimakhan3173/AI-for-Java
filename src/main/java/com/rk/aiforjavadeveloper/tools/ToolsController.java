package com.rk.aiforjavadeveloper.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolsController {

    private final ChatClient chatClient;

    public ToolsController(ChatClient.Builder builder, BankingTools bankingTools) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a banking assistant. Never guess balances, exchange rates or response codes:
                        always use the provided tools for them. Answer briefly.
                        """)
                .defaultTools(bankingTools)
                .build();
    }

    @GetMapping("/tools-chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
