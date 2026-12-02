package com.example.frontend_service.service;

import com.example.frontend_service.dto.UserRequest;
import com.example.frontend_service.dto.UserResponse;
import com.example.frontend_service.entity.User;
import com.example.frontend_service.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    public final UserRepository userRepository;
    public final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository =userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    @Transactional
    public UserResponse registerUser(UserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedNumber = request.number().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Entered Email Already Exists");
        }

        if (userRepository.existsByNumber(normalizedNumber)) {
            throw new IllegalArgumentException("Entered number already exists");
        }

        User user = new User(
                request.name().trim(),
                normalizedEmail,
                normalizedNumber,
                passwordEncoder.encode(request.passwordHash()),
                request.address().trim()
        );
        User response = userRepository.save(user);
        return UserResponse.fromEntity(response);
    }
}
