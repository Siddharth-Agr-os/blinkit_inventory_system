package com.example.inventory_service.service;


import com.example.inventory_service.dto.ItemAddNotificationRequest;
import com.example.inventory_service.dto.ProductRequest;
import com.example.inventory_service.dto.ProductResponse;
import com.example.inventory_service.entity.Products;
import com.example.inventory_service.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
// Replaced java.util.logging.Logger with org.slf4j.Logger to match LoggerFactory.getLogger

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final NotificationClientService notificationClientService;
    public ProductService(ProductRepository productRepository, NotificationClientService notificationClientService) {
        this.productRepository = productRepository;
        this.notificationClientService = notificationClientService;
    }

    // Overloaded createProduct to preserve backward compatibility when recipientEmail is not supplied
    @Transactional
    public ProductResponse createProduct(Long userId, ProductRequest request) {
        return createProduct(userId, null, request);
    }

    // Updated createProduct to accept recipientEmail and trigger ItemAddNotificationRequest via NotificationClientService
    @Transactional
    public ProductResponse createProduct(Long userId, String recipientEmail, ProductRequest request) {
        if (productRepository.existsByNameIgnoreCaseAndUserId(request.name(), userId)) {
            throw new IllegalArgumentException("You already have this product");
        }
        Products product = new Products(
                userId,
                request.name(),
                request.quantity(),
                request.category(),
                request.price()
        );
        Products response = productRepository.save(product);

        // Build and send the item-added notification when a valid recipient email is provided
        if (recipientEmail != null && !recipientEmail.isBlank()) {
            ItemAddNotificationRequest notificationRequest = new ItemAddNotificationRequest(
                    recipientEmail.trim(),
                    response.getName(),
                    response.getCategory(),
                    response.getPrice(),
                    response.getQuantity()
            );
            try {
                // Call notification-service; catch errors so notification failure does not roll back product creation
                notificationClientService.mailSender(notificationRequest);
            } catch (Exception ex) {
                log.error("Failed to send item-added notification for product {} to {}: {}",
                        response.getId(), recipientEmail, ex.getMessage());
            }
        } else {
            log.warn("Skipping item-added notification for product {}: X-User-Email header was not provided",
                    response.getId());
        }

        return ProductResponse.fromEntity(response);
    }

    @Transactional
    public List<ProductResponse> getProductsFormUser(Long userId) {
        return productRepository.findAllByUserId(userId)
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    @Transactional
    public List<ProductResponse> getProductsByCategory(Long userId, String category) {
        return productRepository.findAllByUserIdAndCategoryIgnoreCase(userId, category)
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ProductResponse updateProduct(Long userId, Long productId, ProductRequest request) {
        Products product = productRepository.findByIdAndUserId(productId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Product Not found"));

        if (productRepository.existsByNameIgnoreCaseAndUserIdAndIdNot(request.name(), userId, productId)) {
            throw new IllegalArgumentException("You already have another product with this name!!");
        }

        product.setName(request.name());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        return ProductResponse.fromEntity(productRepository.save(product));
    }
    @Transactional
    public void deleteProduct(Long productId, Long userId) {
        Products product =  productRepository.findByIdAndUserId(productId, userId)
                .orElseThrow(() -> new IllegalArgumentException("The entered product does not exists"));

        productRepository.delete(product);
    }
}
