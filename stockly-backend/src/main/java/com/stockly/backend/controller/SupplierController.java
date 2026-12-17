package com.stockly.backend.controller;

import com.stockly.backend.model.Supplier;
import com.stockly.backend.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST API controller handling Stockly supplier CRUD endpoints.
 */
@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService service;

    public SupplierController(SupplierService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Supplier>> listSuppliers() {
        return ResponseEntity.ok(service.getAllSuppliers());
    }

    @GetMapping("/{supplierId}")
    public ResponseEntity<Supplier> fetchSupplierDetails(@PathVariable("supplierId") Long supplierId) {
        return ResponseEntity.ok(service.getSupplierById(supplierId));
    }

    @PostMapping
    public ResponseEntity<Supplier> createSupplier(@RequestBody Supplier payload) {
        Supplier created = service.createSupplier(payload);
        URI resourceLocation = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(resourceLocation).body(created);
    }

    @PutMapping("/{supplierId}")
    public ResponseEntity<Supplier> updateSupplier(
            @PathVariable("supplierId") Long supplierId,
            @RequestBody Supplier payload
    ) {
        return ResponseEntity.ok(service.updateSupplier(supplierId, payload));
    }

    @DeleteMapping("/{supplierId}")
    public ResponseEntity<Void> removeSupplier(@PathVariable("supplierId") Long supplierId) {
        service.deleteSupplier(supplierId);
        return ResponseEntity.noContent().build();
    }
}
