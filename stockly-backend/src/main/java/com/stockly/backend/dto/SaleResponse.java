package com.stockly.backend.dto;

import com.stockly.backend.model.Sale;

import java.time.Instant;
import java.util.List;

public record SaleResponse(
        Long id,
        String customerName,
        Double totalAmount,
        Instant saleDate,
        List<SaleLineItemResponse> items
) {
    public record SaleLineItemResponse(
            Long productId,
            String productName,
            Integer quantity,
            Double unitPrice,
            Double lineTotal
    ) {
    }

    public static SaleResponse from(Sale sale) {
        List<SaleLineItemResponse> lineItems = sale.getItems().stream()
                .map(item -> new SaleLineItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                ))
                .toList();
        return new SaleResponse(
                sale.getId(),
                sale.getCustomerName(),
                sale.getTotalAmount(),
                sale.getSaleDate(),
                lineItems
        );
    }
}
