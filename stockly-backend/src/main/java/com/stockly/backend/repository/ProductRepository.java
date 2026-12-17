package com.stockly.backend.repository;

import com.stockly.backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for Stockly products backed by MySQL.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory_NameIgnoreCase(String categoryName);

    boolean existsBySkuIgnoreCase(String sku);
}
