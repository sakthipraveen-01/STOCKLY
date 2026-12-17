package com.stockly.backend.fundamentals;

/**
 * Contract defining core inventory stock operations for Stockly items.
 */
public interface Stockable {

    void addStock(int amount);

    void reduceStock(int amount) throws InsufficientStockException;

    double calculateStockValue();

    boolean isLowStock(int threshold);
}
