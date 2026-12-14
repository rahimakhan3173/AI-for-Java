package com.rk.aiforjavadeveloper.transaction.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description shown at the top of the Swagger UI. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI transactionExplainerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Transaction Explainer API")
                .version("0.0.1")
                .description("Explains ISO 8583 card transactions (sent as JSON). Facts are decoded in code; "
                        + "a local Llama model writes the summary. All sample data is fictional."));
    }
}
