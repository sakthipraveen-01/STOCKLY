package com.stockly.backend.controller;

import com.stockly.backend.dto.InventoryMovementResponse;
import com.stockly.backend.dto.ProductResponse;
import com.stockly.backend.dto.StockAdjustmentRequest;
import com.stockly.backend.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API controller handling Stockly inventory adjustments, movements, and low-stock queries.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> listLowStockProducts(
            @RequestParam(name = "threshold", defaultValue = "10") int threshold
    ) {
        return ResponseEntity.ok(service.getLowStockProducts(threshold));
    }

    @GetMapping("/movements")
    public ResponseEntity<List<InventoryMovementResponse>> listInventoryMovements() {
        return ResponseEntity.ok(service.getMovements());
    }

    @PostMapping("/adjust")
    public ResponseEntity<InventoryMovementResponse> adjustProductStock(@RequestBody StockAdjustmentRequest payload) {
        return ResponseEntity.ok(service.adjustStock(payload));
    }
}
