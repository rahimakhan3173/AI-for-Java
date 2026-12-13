package com.rk.aiforjavadeveloper.transaction.exception;

import java.time.Instant;
import java.util.List;

/** Uniform JSON error body returned by {@link GlobalExceptionHandler}. */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details,
        String path) {}
