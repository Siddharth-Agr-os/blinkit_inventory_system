package com.example.inventory_service.service;


import com.example.inventory_service.dto.ProductRequest;
import com.example.inventory_service.dto.ProductResponse;
import com.example.inventory_service.entity.Products;
import com.example.inventory_service.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(Long userId, ProductRequest request) {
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
