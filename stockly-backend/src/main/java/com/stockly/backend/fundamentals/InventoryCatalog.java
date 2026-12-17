package com.stockly.backend.fundamentals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Manages Stockly products using Java Collections (Map, List, and Set).
 */
public class InventoryCatalog {

    private final Map<Integer, ProductItem> productsById = new LinkedHashMap<>();

    public void addProduct(ProductItem product) {
        if (product == null) {
            throw new InvalidStockOperationException("Product cannot be null");
        }
        if (productsById.containsKey(product.getId())) {
            throw new InvalidStockOperationException("Duplicate product ID: " + product.getId());
        }
        productsById.put(product.getId(), product);
    }

    public ProductItem findById(int id) {
        ProductItem product = productsById.get(id);
        if (product == null) {
            throw new InvalidStockOperationException("Product not found with ID: " + id);
        }
        return product;
    }

    public void restockProduct(int id, int amount) {
        findById(id).addStock(amount);
    }

    public void sellProduct(int id, int quantity) throws InsufficientStockException {
        findById(id).reduceStock(quantity);
    }

    public List<ProductItem> getAllProducts() {
        return Collections.unmodifiableList(new ArrayList<>(productsById.values()));
    }

    public List<ProductItem> getLowStockProducts(int threshold) {
        List<ProductItem> lowStock = new ArrayList<>();
        for (ProductItem product : productsById.values()) {
            if (product.isLowStock(threshold)) {
                lowStock.add(product);
            }
        }
        return Collections.unmodifiableList(lowStock);
    }

    public Set<String> getUniqueCategories() {
        Set<String> categories = new TreeSet<>();
        for (ProductItem product : productsById.values()) {
            categories.add(product.getCategory());
        }
        return Collections.unmodifiableSet(categories);
    }

    public double getTotalInventoryValue() {
        double total = 0.0;
        for (ProductItem product : productsById.values()) {
            total += product.calculateStockValue();
        }
        return total;
    }
}
