package com.stockly.backend.service;

import com.stockly.backend.dto.DashboardSummary;
import com.stockly.backend.model.Product;
import com.stockly.backend.model.Sale;
import com.stockly.backend.repository.CategoryRepository;
import com.stockly.backend.repository.ProductRepository;
import com.stockly.backend.repository.SaleRepository;
import com.stockly.backend.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final SaleRepository saleRepository;

    public DashboardService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository,
            SaleRepository saleRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.saleRepository = saleRepository;
    }

    public DashboardSummary getSummary(int lowStockThreshold) {
        List<Product> products = productRepository.findAll();
        long lowStockCount = products.stream()
                .filter(p -> p.getStockQuantity() <= lowStockThreshold)
                .count();
        double inventoryValue = products.stream()
                .mapToDouble(p -> p.getPrice() * p.getStockQuantity())
                .sum();

        List<Sale> sales = saleRepository.findAll();
        double totalRevenue = sales.stream()
                .mapToDouble(Sale::getTotalAmount)
                .sum();

        return new DashboardSummary(
                products.size(),
                categoryRepository.count(),
                supplierRepository.count(),
                lowStockCount,
                inventoryValue,
                sales.size(),
                totalRevenue
        );
    }
}
