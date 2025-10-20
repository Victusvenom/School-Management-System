package com.example.controller;

import com.example.dto.UpdateUserRequest;
import com.example.dto.UserResponse;
import com.example.entity.Role;
import com.example.entity.Student;
import com.example.entity.Teacher;
import com.example.entity.User;
import com.example.repository.RoleRepository;
import com.example.repository.StudentRepository;
import com.example.repository.TeacherRepository;
import com.example.repository.UserRepository;
import com.example.service.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    // ✅ Get all users as DTOs
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(user -> {
                    String roleName = user.getRoles().stream()
                            .findFirst()
                            .map(Role::getName)
                            .orElse("No Role");
                    return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), roleName);
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // ✅ Update user
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = optionalUser.get();

        // ✅ Update basic fields (username/email) for all users
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            user.setUsername(request.getUsername());
        }
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            user.setEmail(request.getEmail());
        }

        // ✅ Update teacher-specific info if the user is already a teacher
        String currentRole = user.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .orElse("ROLE_STUDENT");

        if ("ROLE_TEACHER".equalsIgnoreCase(currentRole)) {
            Teacher teacher = teacherRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Teacher record not found"));

            if (request.getDesignation() != null && !request.getDesignation().isEmpty()) {
                teacher.setDesignation(request.getDesignation());
            }

            teacherRepository.save(teacher);
        }

        // ✅ Promote student → teacher (one-way promotion)
        if (request.getRole() != null && request.getRole().equalsIgnoreCase("ROLE_TEACHER") &&
                "ROLE_STUDENT".equalsIgnoreCase(currentRole)) {

            Role teacherRole = roleRepository.findByName("ROLE_TEACHER")
                    .orElseThrow(() -> new RuntimeException("Role not found: ROLE_TEACHER"));

            user.setRoles(Set.of(teacherRole));

            // Remove from student table
            studentRepository.findByUserId(user.getId()).ifPresent(studentRepository::delete);

            // Create teacher record
            if (teacherRepository.findByUserId(user.getId()).isEmpty()) {
                Teacher teacher = new Teacher();
                teacher.setUserId(user.getId());
                teacher.setName(user.getUsername());
                teacher.setDesignation(
                        request.getDesignation() != null ? request.getDesignation() : "Not Assigned"
                );
                teacherRepository.save(teacher);
            }
        }

        // ✅ Save user
        User updated = userRepository.save(user);

        // ✅ Prepare response
        String roleName = updated.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .orElse("No Role");

        UserResponse responseDto = new UserResponse(
                updated.getId(),
                updated.getUsername(),
                updated.getEmail(),
                roleName
        );

        // ✅ Kafka event
        String kafkaMessage = String.format(
                "UserUpdated: {id: %d, username: '%s', email: '%s', role: '%s'}",
                updated.getId(),
                updated.getUsername(),
                updated.getEmail(),
                roleName
        );
        kafkaProducerService.sendMessage(kafkaMessage);

        return ResponseEntity.ok(responseDto);
    }
    // ✅ Delete user
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        User user = optionalUser.get();

        // Delete associated Student/Teacher records if they exist
        studentRepository.findByUserId(user.getId()).ifPresent(studentRepository::delete);
        teacherRepository.findByUserId(user.getId()).ifPresent(teacherRepository::delete);

        // Delete user
        userRepository.delete(user);

        // Kafka event
        String kafkaMessage = String.format(
                "UserDeleted: {id: %d, username: '%s'}",
                user.getId(),
                user.getUsername()
        );
        kafkaProducerService.sendMessage(kafkaMessage);

        response.put("status", "success");
        response.put("message", "User and associated student/teacher deleted successfully!");
        response.put("userId", id);

        return ResponseEntity.ok(response);
    }
}
