package com.example.frontend_service.entity;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 200, unique = true)
    private String email;

    @Column(nullable = false, length = 20, unique = true)
    private String number;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String address;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant created_at;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updated_at;

    public User() {
    }

    public User(String name, String email, String number, String passwordHash, String address) {
        this.name = name;
        this.email = email;
        this.number = number;
        this.passwordHash = passwordHash;
        this.address = address;
    }
    public Long getId() {return this.id;};
    public void setId(Long id) {this.id = id;};

    public String getName() {return this.name;};
    public void setName(String name) {this.name = name;};

    public String getEmail() {return this.email;};
    public void setEmail(String email) {this.email = email;};

    public String getNumber() {return this.number;};
    public void setNumber(String number) {this.number = number;};

    public String getPasswordHash() {return this.passwordHash;};
    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;};

    public String getAddress() {return this.address;};
    public void setAddress(String address) {this.address = address;};

    public Instant getCreated_at() {return created_at;};
    public Instant getUpdated_at() {return this.updated_at;};
}
