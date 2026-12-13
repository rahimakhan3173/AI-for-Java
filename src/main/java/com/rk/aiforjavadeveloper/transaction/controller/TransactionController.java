package com.rk.aiforjavadeveloper.transaction.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rk.aiforjavadeveloper.transaction.model.TransactionExplanation;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.service.TransactionService;

@RestController
@RequestMapping("/v1")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/explain")
    public TransactionExplanation explain(@RequestBody TransactionRequest request) {
        return service.explain(request);
    }

    @GetMapping("/samples")
    public Map<String, TransactionRequest> samples() {
        return service.listSamples();
    }

    @GetMapping("/samples/{name}/explain")
    public TransactionExplanation explainSample(@PathVariable String name) {
        return service.explainSample(name);
    }
}
