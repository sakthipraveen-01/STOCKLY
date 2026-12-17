package com.stockly.backend.service;

import com.stockly.backend.dto.ProductRequest;
import com.stockly.backend.dto.ProductResponse;
import com.stockly.backend.exception.ResourceNotFoundException;
import com.stockly.backend.model.Category;
import com.stockly.backend.model.Product;
import com.stockly.backend.model.Supplier;
import com.stockly.backend.repository.CategoryRepository;
import com.stockly.backend.repository.InventoryRecordRepository;
import com.stockly.backend.repository.ProductRepository;
import com.stockly.backend.repository.SaleItemRepository;
import com.stockly.backend.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic layer for Stockly products backed by Spring Data JPA.
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final InventoryRecordRepository inventoryRecordRepository;
    private final SaleItemRepository saleItemRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository,
            InventoryRecordRepository inventoryRecordRepository,
            SaleItemRepository saleItemRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.inventoryRecordRepository = inventoryRecordRepository;
        this.saleItemRepository = saleItemRepository;
    }

    public List<ProductResponse> getProducts(String categoryName) {
        List<Product> products = (categoryName != null && !categoryName.isBlank())
                ? productRepository.findByCategory_NameIgnoreCase(categoryName.trim())
                : productRepository.findAll();

        return products.stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        return ProductResponse.from(findProductOrThrow(id));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product existing = findProductOrThrow(id);
        applyRequest(existing, request);
        return ProductResponse.from(productRepository.save(existing));
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with ID: " + id);
        }
        inventoryRecordRepository.deleteByProduct_Id(id);
        saleItemRepository.deleteByProduct_Id(id);
        productRepository.deleteById(id);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private void applyRequest(Product target, ProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Product payload is required");
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (request.price() == null || request.price() < 0) {
            throw new IllegalArgumentException("Product price must be 0 or greater");
        }
        if (request.stockQuantity() == null || request.stockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity must be 0 or greater");
        }
        if (request.categoryId() == null) {
            throw new IllegalArgumentException("Category ID is required");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.categoryId()));

        Supplier supplier = null;
        if (request.supplierId() != null) {
            supplier = supplierRepository.findById(request.supplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + request.supplierId()));
        }

        String normalizedSku = (request.sku() == null || request.sku().isBlank()) ? null : request.sku().trim();
        if (normalizedSku != null && !normalizedSku.equalsIgnoreCase(target.getSku())
                && productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new IllegalArgumentException("SKU already exists: " + normalizedSku);
        }

        target.setName(request.name().trim());
        target.setSku(normalizedSku);
        target.setPrice(request.price());
        target.setStockQuantity(request.stockQuantity());
        target.setCategory(category);
        target.setSupplier(supplier);
    }
}
