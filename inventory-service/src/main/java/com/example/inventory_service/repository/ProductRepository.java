package com.example.inventory_service.repository;

import com.example.inventory_service.entity.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Products, Long> {
    Optional<Products> findByCategory(String category);
    boolean existsByCategory(String category);
}
