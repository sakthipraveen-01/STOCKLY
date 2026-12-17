package com.stockly.backend.dto;

/**
 * Request payload for creating or updating a Stockly product.
 */
public record ProductRequest(
        String name,
        String sku,
        Double price,
        Integer stockQuantity,
        Long categoryId,
        Long supplierId
) {
}
