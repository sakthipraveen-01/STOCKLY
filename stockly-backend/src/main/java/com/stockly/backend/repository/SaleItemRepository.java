package com.stockly.backend.repository;

import com.stockly.backend.model.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    void deleteByProduct_Id(Long productId);
}
