package com.stockly.backend.service;

import com.stockly.backend.dto.InventoryMovementResponse;
import com.stockly.backend.dto.ProductResponse;
import com.stockly.backend.dto.StockAdjustmentRequest;
import com.stockly.backend.exception.ResourceNotFoundException;
import com.stockly.backend.model.InventoryRecord;
import com.stockly.backend.model.Product;
import com.stockly.backend.repository.InventoryRecordRepository;
import com.stockly.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryRecordRepository inventoryRecordRepository;

    public InventoryService(ProductRepository productRepository, InventoryRecordRepository inventoryRecordRepository) {
        this.productRepository = productRepository;
        this.inventoryRecordRepository = inventoryRecordRepository;
    }

    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findAll().stream()
                .filter(product -> product.getStockQuantity() <= threshold)
                .map(ProductResponse::from)
                .toList();
    }

    public List<InventoryMovementResponse> getMovements() {
        return inventoryRecordRepository.findAllByOrderByRecordedAtDesc().stream()
                .map(InventoryMovementResponse::from)
                .toList();
    }

    @Transactional
    public InventoryMovementResponse adjustStock(StockAdjustmentRequest request) {
        if (request == null || request.productId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        if (request.quantityDelta() == null || request.quantityDelta() == 0) {
            throw new IllegalArgumentException("Quantity delta must be non-zero");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.productId()));

        int updatedStock = product.getStockQuantity() + request.quantityDelta();
        if (updatedStock < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock for '" + product.getName() + "': available " + product.getStockQuantity());
        }

        product.setStockQuantity(updatedStock);
        productRepository.save(product);

        String changeType = (request.changeType() == null || request.changeType().isBlank())
                ? (request.quantityDelta() > 0 ? "RESTOCK" : "ADJUSTMENT")
                : request.changeType().trim().toUpperCase();

        InventoryRecord record = new InventoryRecord(
                product,
                changeType,
                request.quantityDelta(),
                updatedStock,
                request.note()
        );
        return InventoryMovementResponse.from(inventoryRecordRepository.save(record));
    }
}
