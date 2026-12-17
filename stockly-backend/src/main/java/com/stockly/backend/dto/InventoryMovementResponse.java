package com.stockly.backend.dto;

import com.stockly.backend.model.InventoryRecord;

import java.time.Instant;

public record InventoryMovementResponse(
        Long id,
        Long productId,
        String productName,
        String changeType,
        Integer quantityDelta,
        Integer resultingStock,
        String note,
        Instant recordedAt
) {
    public static InventoryMovementResponse from(InventoryRecord record) {
        return new InventoryMovementResponse(
                record.getId(),
                record.getProduct().getId(),
                record.getProduct().getName(),
                record.getChangeType(),
                record.getQuantityDelta(),
                record.getResultingStock(),
                record.getNote(),
                record.getRecordedAt()
        );
    }
}
