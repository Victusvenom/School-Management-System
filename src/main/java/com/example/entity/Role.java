package com.example.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String name; // e.g., "ROLE_STUDENT", "ROLE_TEACHER", "ROLE_ADMIN"

    // Constructors
    public Role() {}

    public Role(String name) {
        this.name = name;
    }

}

