package com.stockly.backend.exception;

import java.time.Instant;

/**
 * Structured error JSON returned by Stockly REST endpoints.
 */
public record StocklyErrorPayload(
        Instant timestamp,
        int status,
        String errorCode,
        String detail,
        String endpoint
) {
}
