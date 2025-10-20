package com.example.repository;
import com.example.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    // Optional: find all students in a class
    List<Student> findByClassName(Long className);

    // Optional: find by userId (to fetch student's user info)
    Optional<Student> findByUserId(Long userId);
}
