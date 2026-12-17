package com.stockly.backend.fundamentals;

/**
 * Checked exception thrown when requested stock quantity exceeds available stock.
 */
public class InsufficientStockException extends Exception {

    private final String productName;
    private final int requestedQuantity;
    private final int availableQuantity;

    public InsufficientStockException(String productName, int requestedQuantity, int availableQuantity) {
        super("Insufficient stock for '" + productName + "': requested "
                + requestedQuantity + ", available " + availableQuantity);
        this.productName = productName;
        this.requestedQuantity = requestedQuantity;
        this.availableQuantity = availableQuantity;
    }

    public String getProductName() {
        return productName;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
