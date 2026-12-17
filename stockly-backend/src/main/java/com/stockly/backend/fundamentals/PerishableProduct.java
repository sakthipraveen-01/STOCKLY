package com.stockly.backend.fundamentals;

import java.time.LocalDate;

/**
 * Perishable product extending ProductItem to demonstrate inheritance and method overriding.
 */
public class PerishableProduct extends ProductItem {

    private LocalDate expiryDate;

    public PerishableProduct(int id, String name, String category, double unitPrice, int quantity, LocalDate expiryDate) {
        super(id, name, category, unitPrice, quantity);
        setExpiryDate(expiryDate);
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public final void setExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new InvalidStockOperationException("Expiry date cannot be null");
        }
        this.expiryDate = expiryDate;
    }

    public boolean isExpired(LocalDate referenceDate) {
        return referenceDate.isAfter(expiryDate);
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | Expires: " + expiryDate;
    }
}
