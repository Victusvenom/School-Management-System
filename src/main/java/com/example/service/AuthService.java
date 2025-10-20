package com.example.service;

import com.example.dto.AuthRequest;
import com.example.entity.Role;
import com.example.entity.Student;
import com.example.entity.Teacher;
import com.example.entity.User;
import com.example.repository.RoleRepository;
import com.example.repository.StudentRepository;
import com.example.repository.TeacherRepository;
import com.example.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ------------------ Register ------------------
    public User register(AuthRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        // Check for duplicate email
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists!");
        }
        List<Role> roles = request.getRoles().stream()
                .map(roleName -> roleRepository.findByName("ROLE_" + roleName.toUpperCase())
                        .orElseGet(() -> roleRepository.save(new Role("ROLE_" + roleName.toUpperCase())))
                )
                .collect(Collectors.toList());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(new HashSet<>(roles));

        user = userRepository.save(user);

        if (request.getRoles().contains("STUDENT")) {
            Student student = new Student();
            student.setName(request.getName());
            student.setClassName(Long.parseLong(request.getClassName()));
            student.setUserId(user.getId());
            studentRepository.save(student);
        }

        if (request.getRoles().contains("TEACHER")) {
            Teacher teacher = new Teacher();
            teacher.setName(request.getName());
            teacher.setDesignation(request.getDesignation());
            teacher.setUserId(user.getId());
            teacherRepository.save(teacher);
        }

        return user;
    }

    // ------------------ Login ------------------
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        return user;
    }
}
