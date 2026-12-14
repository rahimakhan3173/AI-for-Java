package com.rk.aiforjavadeveloper.transaction.controller;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rk.aiforjavadeveloper.transaction.exception.ErrorResponse;
import com.rk.aiforjavadeveloper.transaction.model.TransactionExplanation;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.service.TransactionService;

@RestController
@RequestMapping("/api")
@Tag(name = "Transaction Explainer", description = "Explain ISO 8583 transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @Operation(summary = "Explain a transaction",
            description = "Validates and decodes the transaction, then returns a structured explanation.")
    @ApiResponse(responseCode = "200", description = "Explanation produced")
    @ApiResponse(responseCode = "400", description = "Invalid transaction fields or body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "Language model unavailable or returned unusable output",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/explain")
    public TransactionExplanation explain(@RequestBody TransactionRequest request) {
        return service.explain(request);
    }

    @Operation(summary = "List sample transactions", description = "Five fictional samples; card numbers are masked.")
    @GetMapping("/samples")
    public Map<String, TransactionRequest> samples() {
        return service.listSamples();
    }

    @Operation(summary = "Explain a sample transaction")
    @ApiResponse(responseCode = "200", description = "Explanation produced")
    @ApiResponse(responseCode = "404", description = "Unknown sample name",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "Language model unavailable or returned unusable output",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/samples/{name}/explain")
    public TransactionExplanation explainSample(
            @Parameter(description = "approved-purchase, insufficient-funds, do-not-honor, atm-withdrawal or reversal",
                    example = "insufficient-funds")
            @PathVariable String name) {
        return service.explainSample(name);
    }
}
