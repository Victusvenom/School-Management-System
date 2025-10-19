package com.example.dto;
import lombok.Data;

import java.util.List;
@Data
public class AuthRequest {

    private String username;
        private String email;
        private String password;

        // Student-specific
        private String name;
        private String className;

        // Teacher-specific
        private String designation;
    private List<String> roles;
}

