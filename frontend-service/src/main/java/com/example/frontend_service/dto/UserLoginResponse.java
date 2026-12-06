package com.example.frontend_service.dto;

import com.example.frontend_service.entity.User;

public record UserLoginResponse(
        Long id,
        String name,
        String email,
        String number,
        String address
) {
    public static UserLoginResponse fromEntity(User user) {
        return new UserLoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getNumber(),
                user.getAddress()
        );
    }
}
