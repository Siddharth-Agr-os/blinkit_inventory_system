package com.example.frontend_service.repository;

import com.example.frontend_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByNumber(String number);

    boolean existsByEmail(String email);
    boolean existsByNumber(String number);
}
