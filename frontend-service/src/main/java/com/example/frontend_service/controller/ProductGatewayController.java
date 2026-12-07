package com.example.frontend_service.controller;

import com.example.frontend_service.service.ProductClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductGatewayController {

    private final ProductClientService productClientService;

    public ProductGatewayController(ProductClientService productClientService) {
        this.productClientService = productClientService;
    }

    @GetMapping
    public ResponseEntity<String> getProducts(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String category
    ) {
        return productClientService.getProducts(userId, category);
    }

    @PostMapping
    public ResponseEntity<String> addProduct(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody String body
    ) {
        return productClientService.createProduct(userId, body);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<String> updateProduct(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId,
            @RequestBody String body
    ) {
        return productClientService.updateProduct(userId, productId, body);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId
    ) {
        return productClientService.deleteProduct(userId, productId);
    }
}