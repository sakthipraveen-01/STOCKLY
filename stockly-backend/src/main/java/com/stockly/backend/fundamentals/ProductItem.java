package com.stockly.backend.fundamentals;

/**
 * Standard inventory product demonstrating constructors, encapsulation, and interface implementation.
 */
public class ProductItem extends BaseEntity implements Stockable {

    private String category;
    private double unitPrice;
    private int quantity;

    public ProductItem(int id, String name, String category, double unitPrice) {
        this(id, name, category, unitPrice, 0);
    }

    public ProductItem(int id, String name, String category, double unitPrice, int quantity) {
        super(id, name);
        setCategory(category);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
    }

    public String getCategory() {
        return category;
    }

    public final void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new InvalidStockOperationException("Category cannot be blank");
        }
        this.category = category.trim();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public final void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new InvalidStockOperationException("Unit price cannot be negative: " + unitPrice);
        }
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new InvalidStockOperationException("Quantity cannot be negative: " + quantity);
        }
        this.quantity = quantity;
    }

    @Override
    public void addStock(int amount) {
        if (amount <= 0) {
            throw new InvalidStockOperationException("Restock amount must be positive: " + amount);
        }
        this.quantity += amount;
    }

    @Override
    public void reduceStock(int amount) throws InsufficientStockException {
        if (amount <= 0) {
            throw new InvalidStockOperationException("Sale quantity must be positive: " + amount);
        }
        if (amount > this.quantity) {
            throw new InsufficientStockException(getName(), amount, this.quantity);
        }
        this.quantity -= amount;
    }

    @Override
    public double calculateStockValue() {
        return unitPrice * quantity;
    }

    @Override
    public boolean isLowStock(int threshold) {
        return quantity <= threshold;
    }

    @Override
    public String getSummary() {
        return String.format("[%d] %s (%s) - Qty: %d, Price: %.2f, Value: %.2f",
                getId(), getName(), category, quantity, unitPrice, calculateStockValue());
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
