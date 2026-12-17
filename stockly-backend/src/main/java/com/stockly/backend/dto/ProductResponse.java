package com.stockly.backend.dto;

import com.stockly.backend.model.Product;

/**
 * Response payload flattening Product entity relationships for REST clients.
 */
public record ProductResponse(
        Long id,
        String name,
        String sku,
        Double price,
        Integer stockQuantity,
        Long categoryId,
        String categoryName,
        Long supplierId,
        String supplierName
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getSupplier() != null ? product.getSupplier().getId() : null,
                product.getSupplier() != null ? product.getSupplier().getName() : null
        );
    }
}
