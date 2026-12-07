package com.example.frontend_service.service;

import com.example.frontend_service.entity.User;
import com.example.frontend_service.repository.UserRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ProductClientService {

    private final RestClient restClient;
    private final UserRepository userRepository;

    public ProductClientService(UserRepository userRepository) {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081/api/products")
                .build();
        this.userRepository = userRepository;
    }

    private void verifyUser(Long userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User does not exist!!");
        }
    }

    public ResponseEntity<String> getProducts(Long userId, String category) {
        verifyUser(userId);
        String uri = (category != null && !category.isBlank()) ? "?category=" + category : "";
        return restClient.get()
                .uri(uri)
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .toEntity(String.class);
    }

    public ResponseEntity<String> createProduct(Long userId, String requestBody) {
        // Fetch the user so we can both verify existence and forward their email for item-added notifications
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist!!"));
        return restClient.post()
                .header("X-User-Id", String.valueOf(userId))
                // Forward X-User-Email to inventory-service for notification-service
                .header("X-User-Email", user.getEmail())
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);
    }

    public ResponseEntity<String> updateProduct(Long userId, Long productId, String requestBody) {
        verifyUser(userId);
        return restClient.put()
                .uri("/{productId}", productId)
                .header("X-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);
    }

    public ResponseEntity<Void> deleteProduct(Long userId, Long productId) {
        verifyUser(userId);
        return restClient.delete()
                .uri("/{productId}", productId)
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .toBodilessEntity();
    }
}