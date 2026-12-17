package com.stockly.backend.dto;

public record DashboardSummary(
        long totalProducts,
        long totalCategories,
        long totalSuppliers,
        long lowStockCount,
        double totalInventoryValue,
        long totalSalesCount,
        double totalRevenue
) {
}
