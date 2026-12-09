package com.rk.aiforjavadeveloper.Chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final ChatClient memoryClient;


    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a highly skilled and experienced senior software engineer . answer it at most 3 lines")
                .build();
        // inside the constructor, after chatClient is built:
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(10)
                .build();

        this.memoryClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @GetMapping("/chat")
    public Flux<String> chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }


//    map response on entity
    @GetMapping("/recommend")
    public BookRecommendation recommend(@RequestParam String message) {
        return chatClient.prompt()
                .user( message)
                .call()
                .entity(BookRecommendation.class);
    }

    @GetMapping("/explain")
    public String explain(
            @RequestParam String topic,
            @RequestParam(defaultValue = "intermediate") String level,
            @RequestParam(defaultValue = "3") int sentences) {

        return chatClient.prompt()
                .system("You are a friendly Java mentor. Keep answers accurate and short.")
                .user(u -> u.text("Explain {topic} to a {level} Java developer in {sentences} sentences.")
                        .param("topic", topic)
                        .param("level", level)
                        .param("sentences", sentences))
                .call()
                .content();
    }

//    few shots
    @GetMapping("/sentiment")
    public String sentiment(@RequestParam String text) {
        return chatClient.prompt()
                .system("""
                        You classify the sentiment of a text as POSITIVE, NEGATIVE or NEUTRAL.
                        Reply with only the label, nothing else.
    
                        Examples:
                        Text: "This course is amazing, I learned so much!"
                        Label: POSITIVE
    
                        Text: "The app keeps crashing and support never replies."
                        Label: NEGATIVE
    
                        Text: "The meeting is at 3 pm in room 4."
                        Label: NEUTRAL
                        """)
                .user("Text: \"" + text + "\"\nLabel:")
                .call()
                .content();
    }

    @GetMapping("/sentiment-enum")
    public SentimentResult sentimentEnum(@RequestParam String text) {
        return chatClient.prompt()
                .system("Classify the sentiment of the user's text. Give a short reason.")
                .user(text)
                .call()
                .entity(SentimentResult.class);
    }

    @GetMapping("/memory-chat")
    public String memoryChat(@RequestParam String message,
                             @RequestParam(defaultValue = "default") String conversationId) {
        return memoryClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
