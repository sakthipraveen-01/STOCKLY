package com.stockly.backend.fundamentals;

/**
 * Abstract base class demonstrating abstraction, encapsulation, and constructor chaining.
 */
public abstract class BaseEntity {

    private final int id;
    private String name;

    protected BaseEntity(int id, String name) {
        if (id <= 0) {
            throw new InvalidStockOperationException("ID must be positive: " + id);
        }
        this.id = id;
        setName(name);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidStockOperationException("Name cannot be blank");
        }
        this.name = name.trim();
    }

    /**
     * Subclasses provide a formatted summary of the entity.
     */
    public abstract String getSummary();
}
