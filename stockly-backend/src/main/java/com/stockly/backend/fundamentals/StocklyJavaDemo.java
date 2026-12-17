package com.stockly.backend.fundamentals;

import java.time.LocalDate;

/**
 * Console runner demonstrating Module 2 Java Fundamentals for Stockly.
 */
public class StocklyJavaDemo {

    public static void main(String[] args) {
        System.out.println("=== STOCKLY JAVA FUNDAMENTALS DEMO ===");

        // 1. Classes, Objects & Overloaded Constructors
        ProductItem laptop = new ProductItem(1, "Wireless Mouse", "Electronics", 650.0, 12);
        ProductItem keyboard = new ProductItem(2, "Mechanical Keyboard", "Electronics", 2500.0);
        keyboard.addStock(4);

        // 2. Inheritance & Polymorphism (PerishableProduct extends ProductItem extends BaseEntity)
        PerishableProduct inkPack = new PerishableProduct(
                3, "Printer Ink Pack", "Office Supplies", 900.0, 3, LocalDate.of(2027, 6, 30));

        // 3. Collections (InventoryCatalog uses Map, List, Set)
        InventoryCatalog catalog = new InventoryCatalog();
        catalog.addProduct(laptop);
        catalog.addProduct(keyboard);
        catalog.addProduct(inkPack);

        System.out.println("\n--- All Products (Polymorphic getSummary) ---");
        for (BaseEntity entity : catalog.getAllProducts()) {
            System.out.println(entity.getSummary());
        }

        // 4. Interface Reference (Stockable)
        Stockable trackableItem = laptop;
        System.out.printf("\nMouse stock value via Stockable interface: %.2f%n",
                trackableItem.calculateStockValue());

        // 5. Encapsulation Validation (Unchecked Exception)
        try {
            laptop.setUnitPrice(-100.0);
        } catch (InvalidStockOperationException ex) {
            System.out.println("Validation caught: " + ex.getMessage());
        }

        // 6. Checked Exception Handling (try-catch-finally)
        try {
            catalog.sellProduct(1, 5);
            System.out.println("Sold 5 Wireless Mouse. Remaining qty: " + catalog.findById(1).getQuantity());
            catalog.sellProduct(3, 10); // More than available (3)
        } catch (InsufficientStockException ex) {
            System.out.println("Sale failed: " + ex.getMessage());
        } finally {
            System.out.println("Transaction audit log closed.");
        }

        // 7. Collections Summary (Set & List filtering)
        System.out.println("\nUnique Categories (Set): " + catalog.getUniqueCategories());
        System.out.println("Low Stock Items (<= 5): " + catalog.getLowStockProducts(5).size());
        System.out.printf("Total Inventory Value: %.2f%n", catalog.getTotalInventoryValue());
    }
}
