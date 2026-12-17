package com.stockly.backend.controller;

import com.stockly.backend.dto.ProductRequest;
import com.stockly.backend.dto.ProductResponse;
import com.stockly.backend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST API controller handling Stockly product CRUD endpoints.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listInventoryProducts(
            @RequestParam(name = "category", required = false) String categoryFilter
    ) {
        return ResponseEntity.ok(service.getProducts(categoryFilter));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> fetchProductDetails(@PathVariable("productId") Long productId) {
        return ResponseEntity.ok(service.getProductById(productId));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> registerNewProduct(@RequestBody ProductRequest payload) {
        ProductResponse created = service.createProduct(payload);
        URI resourceLocation = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(resourceLocation).body(created);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> modifyProductDetails(
            @PathVariable("productId") Long productId,
            @RequestBody ProductRequest payload
    ) {
        return ResponseEntity.ok(service.updateProduct(productId, payload));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeProductRecord(@PathVariable("productId") Long productId) {
        service.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
