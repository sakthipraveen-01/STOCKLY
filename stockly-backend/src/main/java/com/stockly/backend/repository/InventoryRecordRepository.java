package com.stockly.backend.repository;

import com.stockly.backend.model.InventoryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRecordRepository extends JpaRepository<InventoryRecord, Long> {

    List<InventoryRecord> findAllByOrderByRecordedAtDesc();

    void deleteByProduct_Id(Long productId);
}
