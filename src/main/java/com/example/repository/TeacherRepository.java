package com.example.repository;
import com.example.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    // Optional: find all teachers by designation
    List<Teacher> findByDesignation(String designation);

    // Optional: find by userId (to fetch teacher's user info)
    Optional<Teacher> findByUserId(Long userId);
}

