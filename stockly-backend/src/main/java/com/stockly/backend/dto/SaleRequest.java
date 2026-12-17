package com.stockly.backend.dto;

import java.util.List;

public record SaleRequest(
        String customerName,
        List<SaleLineItemRequest> items
) {
    public record SaleLineItemRequest(Long productId, Integer quantity) {
    }
}
