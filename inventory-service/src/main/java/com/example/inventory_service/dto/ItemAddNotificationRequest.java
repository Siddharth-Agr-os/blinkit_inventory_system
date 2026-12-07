package com.example.inventory_service.dto;

import jakarta.validation.constraints.*;

public record ItemAddNotificationRequest(
        @NotBlank(message = "This field cannot be left blank!!")
        @Email(message = "Enter valid email id")
        String recipientEmail,

        @NotBlank(message = "This field cannot be left blank!!")
        @Size(min = 2, max = 200, message = "See character limits between 2 and 200")
        String name,

        @NotBlank(message = "This field cannot be left blank!!")
        @Size(min = 2, max = 200, message = "See character limits between 2 and 200")
        String category,

        @NotNull(message = "This field cannot be left blank!!")
        @Positive(message = "This must be a natural number!!")
        Double price,

        @NotNull(message = "This filed cannot be left blank")
        @PositiveOrZero(message = "This must be whole number!!")
        Integer stockQuantity
) {
}
