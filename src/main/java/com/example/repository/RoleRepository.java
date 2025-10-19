package com.example.repository;

import com.example.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

  // Find a role by its name, e.g., "ROLE_STUDENT", "ROLE_TEACHER"
  Optional<Role> findByName(String name);
}
