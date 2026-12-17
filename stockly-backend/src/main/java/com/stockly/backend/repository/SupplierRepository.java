package com.stockly.backend.repository;

import com.stockly.backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for Stockly suppliers.
 */
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}
