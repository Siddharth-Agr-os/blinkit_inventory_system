package com.example.frontend_service.dto;

import jakarta.validation.constraints.*;

public record UserRegisterRequest(
    @NotBlank(message = "Name Field is required!!")
    @Size(min = 2, max = 120)
    String name,

    @NotBlank(message = "Email field is required!!")
    @Size(min = 2, max = 200)
    @Email
    String email,

    @NotBlank(message = "Phone number field is required!!")
    @Size(min = 2, max = 20)
    @Pattern(regexp = "^(\\+\\d{1,3}[\\s-]?)?\\d{10}$", message = "Phone number must be 10 digits (with optional country code)")
    String number,

    @NotBlank(message = "Password Field is required!!")
    String passwordHash,

    @NotBlank(message = "Address Field is required!!")
    String address
) {
}
