package com.example.inventory_service.repository;

import com.example.inventory_service.entity.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Products, Long> {
    List<Products> findAllByUserId(Long userId);
    List<Products> findAllByUserIdAndCategoryIgnoreCase(Long userId, String category);
    Optional<Products> findByIdAndUserId(Long id, Long userId);
    Optional<Products> findByCategoryIgnoreCase(String category);
    boolean existsByNameIgnoreCaseAndUserId(String name, Long userId);
    boolean existsByNameIgnoreCaseAndUserIdAndIdNot(String name, Long userId, Long Id);
}
