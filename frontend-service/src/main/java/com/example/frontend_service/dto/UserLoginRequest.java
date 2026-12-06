package com.example.frontend_service.dto;
import jakarta.validation.constraints.*;
public record UserLoginRequest(
        @NotBlank(message = "The name field is necessary!!")
        @Size(min = 2, max = 120, message = "Limit of characters not maintained!!")
        String email,
        @NotBlank(message = "The password field is required!!")
        String passwordHash
) {
}
