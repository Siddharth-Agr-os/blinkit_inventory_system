package com.example.frontend_service.dto;

import com.example.frontend_service.entity.User;

public record UserResponse(
    Long id,
    String name,
    String email,
    String number,
    String address
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getNumber(),
                user.getAddress()
        );
    }
}
