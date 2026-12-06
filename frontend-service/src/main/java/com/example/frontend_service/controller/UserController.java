package com.example.frontend_service.controller;

import com.example.frontend_service.dto.UserLoginRequest;
import com.example.frontend_service.dto.UserLoginResponse;
import com.example.frontend_service.dto.UserRegisterRequest;
import com.example.frontend_service.dto.UserRegisterResponse;
import com.example.frontend_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://127.0.0.1:5500", "http://localhost:5500"})
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponse> registerUser(@Valid @RequestBody UserRegisterRequest request) {
        UserRegisterResponse createdUser = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<UserLoginResponse> loginUser(@Valid @RequestBody UserLoginRequest request) {
        UserLoginResponse response = userService.loginUser(request);
        return  ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
