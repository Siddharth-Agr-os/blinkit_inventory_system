package com.example.inventory_service.dto;

import com.example.inventory_service.entity.Products;

public record ProductResponse(
        Long id,
        String name,
        String category,
        Integer quantity,
        Double price
) {
    public static ProductResponse fromEntity(Products products) {
        return new ProductResponse(
                products.getId(),
                products.getName(),
                products.getCategory(),
                products.getQuantity(),
                products.getPrice()
        );
    }
}
