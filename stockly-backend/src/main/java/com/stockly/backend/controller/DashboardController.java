package com.stockly.backend.controller;

import com.stockly.backend.dto.DashboardSummary;
import com.stockly.backend.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API controller exposing Stockly dashboard summary metrics.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummary> fetchDashboardSummary(
            @RequestParam(name = "lowStockThreshold", defaultValue = "10") int lowStockThreshold
    ) {
        return ResponseEntity.ok(service.getSummary(lowStockThreshold));
    }
}
