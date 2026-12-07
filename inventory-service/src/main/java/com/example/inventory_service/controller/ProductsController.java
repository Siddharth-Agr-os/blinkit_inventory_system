package com.example.inventory_service.controller;

import com.example.inventory_service.dto.ProductRequest;
import com.example.inventory_service.dto.ProductResponse;
import com.example.inventory_service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RestController("api/products")
@CrossOrigin(origins = {"http://127.0.0.1:5500", "http://localhost:5500"})
public class ProductsController {
    private final ProductService productService;
    public ProductsController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(
            @RequestHeader("X-User-Id") Long userId,
            // Added X-User-Email header so the controller can pass the user's email to ProductService for notifications
            @RequestHeader(value = "X-User-Email", required = false) String userEmail,
            @Valid @RequestBody ProductRequest request
            ) {
        // Pass userEmail alongside userId and request to trigger item-added email notification
        ProductResponse response = productService.createProduct(userId, userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String category
    ) {
        if (!category.isBlank()) {
            return ResponseEntity.status(HttpStatus.OK).body(productService.getProductsByCategory(userId, category));
        }
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProductsFormUser(userId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest request
    ) {
        ProductResponse response = productService.updateProduct(userId, productId, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId
    ) {
        productService.deleteProduct(productId, userId);
        return ResponseEntity.noContent().build();
    }
}
