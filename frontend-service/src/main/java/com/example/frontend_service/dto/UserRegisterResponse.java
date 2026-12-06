package com.example.frontend_service.dto;

import com.example.frontend_service.entity.User;

public record UserRegisterResponse(
    Long id,
    String name,
    String email,
    String number,
    String address
) {
    public static UserRegisterResponse fromEntity(User user) {
        return new UserRegisterResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getNumber(),
                user.getAddress()
        );
    }
}
