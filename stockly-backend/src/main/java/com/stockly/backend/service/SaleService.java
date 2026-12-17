package com.stockly.backend.service;

import com.stockly.backend.dto.SaleRequest;
import com.stockly.backend.dto.SaleResponse;
import com.stockly.backend.dto.StockAdjustmentRequest;
import com.stockly.backend.exception.ResourceNotFoundException;
import com.stockly.backend.model.Product;
import com.stockly.backend.model.Sale;
import com.stockly.backend.model.SaleItem;
import com.stockly.backend.repository.ProductRepository;
import com.stockly.backend.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            InventoryService inventoryService
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }

    public List<SaleResponse> getAllSales() {
        return saleRepository.findAllByOrderBySaleDateDesc().stream()
                .map(SaleResponse::from)
                .toList();
    }

    public SaleResponse getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with ID: " + id));
        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse recordSale(SaleRequest request) {
        if (request == null || request.customerName() == null || request.customerName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("At least one sale item is required");
        }

        Sale sale = new Sale(request.customerName().trim(), 0.0);
        double totalAmount = 0.0;

        for (SaleRequest.SaleLineItemRequest itemRequest : request.items()) {
            if (itemRequest.productId() == null || itemRequest.quantity() == null || itemRequest.quantity() <= 0) {
                throw new IllegalArgumentException("Each sale item must have a valid productId and positive quantity");
            }

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemRequest.productId()));

            inventoryService.adjustStock(new StockAdjustmentRequest(
                    product.getId(),
                    -itemRequest.quantity(),
                    "SALE",
                    "Sold to " + sale.getCustomerName()
            ));

            SaleItem saleItem = new SaleItem(product, itemRequest.quantity(), product.getPrice());
            sale.addItem(saleItem);
            totalAmount += saleItem.getLineTotal();
        }

        sale.setTotalAmount(totalAmount);
        return SaleResponse.from(saleRepository.save(sale));
    }

    @Transactional
    public void deleteSale(Long id) {
        if (!saleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sale not found with ID: " + id);
        }
        saleRepository.deleteById(id);
    }

    @Transactional
    public void clearSales() {
        saleRepository.deleteAll();
    }
}
