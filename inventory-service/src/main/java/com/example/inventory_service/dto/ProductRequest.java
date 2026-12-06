package com.example.inventory_service.dto;

import jakarta.validation.constraints.*;

public record ProductRequest(
        @NotBlank(message = "Message Field cannot be left blank!!")
        @Size(min = 2, max = 200)
        String name,

        @NotBlank(message = "Category field cannot be left blank!!")
        @Size(min = 2, max = 200)
        String category,

        @NotNull(message = "Quantity field cannot be left empty!!")
        @PositiveOrZero(message = "Quantity of product must be whole number!!")
        Integer quantity,

        @NotNull(message = "Price field cannot be left negative!!")
        @Positive(message = "Price must be positive or negative!!")
        Double price
) {
}
