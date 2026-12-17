package com.stockly.backend.fundamentals;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JavaFundamentalsTest {

    @Test
    void overloadedConstructorStartsWithZeroQuantityAndAllowsRestock() {
        ProductItem item = new ProductItem(10, "USB-C Cable", "Accessories", 300.0);

        assertEquals(0, item.getQuantity());
        item.addStock(8);
        assertEquals(8, item.getQuantity());
        assertEquals(2400.0, item.calculateStockValue());
    }

    @Test
    void encapsulationRejectsInvalidProductFields() {
        assertThrows(InvalidStockOperationException.class,
                () -> new ProductItem(0, "Monitor", "Electronics", 5000.0, 2));

        ProductItem item = new ProductItem(11, "Monitor", "Electronics", 5000.0, 2);
        assertThrows(InvalidStockOperationException.class, () -> item.setName("   "));
        assertThrows(InvalidStockOperationException.class, () -> item.setUnitPrice(-1.0));
        assertThrows(InvalidStockOperationException.class, () -> item.setQuantity(-5));
    }

    @Test
    void inheritanceAndPolymorphismExtendSummaryAndExpiryCheck() {
        PerishableProduct toner = new PerishableProduct(
                12, "Thermal Paper", "Consumables", 150.0, 10, LocalDate.of(2027, 1, 15));

        BaseEntity polymorphicRef = toner;
        assertTrue(polymorphicRef.getSummary().contains("Thermal Paper"));
        assertTrue(polymorphicRef.getSummary().contains("Expires: 2027-01-15"));
        assertFalse(toner.isExpired(LocalDate.of(2027, 1, 15)));
        assertTrue(toner.isExpired(LocalDate.of(2027, 1, 16)));
    }

    @Test
    void insufficientStockThrowsCheckedExceptionAndPreservesQuantity() {
        ProductItem item = new ProductItem(13, "Barcode Scanner", "Hardware", 1800.0, 3);

        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class, () -> item.reduceStock(5));

        assertEquals("Barcode Scanner", ex.getProductName());
        assertEquals(5, ex.getRequestedQuantity());
        assertEquals(3, ex.getAvailableQuantity());
        assertEquals(3, item.getQuantity());
    }

    @Test
    void catalogCollectionsTrackCategoriesLowStockAndTotalValue() throws InsufficientStockException {
        InventoryCatalog catalog = new InventoryCatalog();
        catalog.addProduct(new ProductItem(1, "Mouse", "Electronics", 500.0, 10));
        catalog.addProduct(new ProductItem(2, "Keyboard", "Electronics", 1500.0, 2));
        catalog.addProduct(new PerishableProduct(
                3, "Label Roll", "Packaging", 200.0, 5, LocalDate.of(2027, 12, 31)));

        catalog.sellProduct(1, 6); // Mouse qty becomes 4

        List<ProductItem> lowStock = catalog.getLowStockProducts(5);
        assertEquals(3, lowStock.size());
        assertEquals(Set.of("Electronics", "Packaging"), catalog.getUniqueCategories());
        assertEquals(4 * 500.0 + 2 * 1500.0 + 5 * 200.0, catalog.getTotalInventoryValue());
    }
}
