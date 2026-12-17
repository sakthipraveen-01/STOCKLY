package com.stockly.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

/**
 * Translates Stockly domain exceptions into structured HTTP error responses.
 */
@RestControllerAdvice
public class StocklyExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<StocklyErrorPayload> handleMissingResource(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<StocklyErrorPayload> handleBadInput(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", ex.getMessage(), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StocklyErrorPayload> handleMalformedPayload(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Malformed or missing request body", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<StocklyErrorPayload> handleDataConflict(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "DATA_CONFLICT",
                "Operation conflicts with existing or referenced records",
                request
        );
    }

    private ResponseEntity<StocklyErrorPayload> buildErrorResponse(
            HttpStatus status,
            String errorCode,
            String detail,
            HttpServletRequest request
    ) {
        StocklyErrorPayload payload = new StocklyErrorPayload(
                Instant.now(),
                status.value(),
                errorCode,
                detail,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(payload);
    }
}
