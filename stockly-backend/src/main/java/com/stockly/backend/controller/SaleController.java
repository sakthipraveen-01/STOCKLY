package com.stockly.backend.controller;

import com.stockly.backend.dto.SaleRequest;
import com.stockly.backend.dto.SaleResponse;
import com.stockly.backend.service.SaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST API controller handling Stockly sales recording and lookup endpoints.
 */
@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService service;

    public SaleController(SaleService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> listSales() {
        return ResponseEntity.ok(service.getAllSales());
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<SaleResponse> fetchSaleDetails(@PathVariable("saleId") Long saleId) {
        return ResponseEntity.ok(service.getSaleById(saleId));
    }

    @PostMapping
    public ResponseEntity<SaleResponse> recordSale(@RequestBody SaleRequest payload) {
        SaleResponse created = service.recordSale(payload);
        URI resourceLocation = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(resourceLocation).body(created);
    }

    @DeleteMapping("/{saleId}")
    public ResponseEntity<Void> removeSale(@PathVariable("saleId") Long saleId) {
        service.deleteSale(saleId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearSalesHistory() {
        service.clearSales();
        return ResponseEntity.noContent().build();
    }
}
