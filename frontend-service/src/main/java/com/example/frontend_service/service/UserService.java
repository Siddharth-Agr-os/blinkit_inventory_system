package com.example.frontend_service.service;

import com.example.frontend_service.dto.UserLoginRequest;
import com.example.frontend_service.dto.UserLoginResponse;
import com.example.frontend_service.dto.UserRegisterRequest;
import com.example.frontend_service.dto.UserRegisterResponse;
import com.example.frontend_service.entity.User;
import com.example.frontend_service.exception.InvalidCredentialException;
import com.example.frontend_service.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {
    public final UserRepository userRepository;
    public final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository =userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    @Transactional
    public UserRegisterResponse registerUser(UserRegisterRequest request) {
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
        return UserRegisterResponse.fromEntity(response);
    }

    @Transactional
    public UserLoginResponse loginUser(UserLoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialException("Invalid email or password!!"));

        if (!passwordEncoder.matches(request.passwordHash(), user.getPasswordHash())) {
            throw new InvalidCredentialException("Invalid email or password!!");
        }
        return UserLoginResponse.fromEntity(user);
    }
}
