package com.stockly.backend.dto;

public record StockAdjustmentRequest(
        Long productId,
        Integer quantityDelta,
        String changeType,
        String note
) {
}
