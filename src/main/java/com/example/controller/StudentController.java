package com.example.controller;

import com.example.entity.Student;
import com.example.entity.User;
import com.example.repository.UserRepository;
import com.example.service.KafkaProducerService;
import com.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    // ✅ Get all students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // ✅ Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        if (student == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(student);
    }

    // ✅ Create student (accepts userId instead of nested User)
    @PostMapping("/save")
    public ResponseEntity<Student> createStudent(@RequestBody Student studentRequest) {
        User user = userRepository.findById(studentRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Student student = new Student();
        student.setName(studentRequest.getName());
        student.setClassName(studentRequest.getClassName());
        student.setUserId(user.getId());

        Student saved = studentService.create(student);

        // Publish Kafka event
        kafkaProducerService.sendMessage("StudentCreated:" + saved.getId());

        return ResponseEntity.ok(saved);
    }

    // ✅ Update student by ID
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student studentRequest) {
        Student updated = studentService.update(id, studentRequest);
        return ResponseEntity.ok(updated);
    }

    // ✅ Delete student by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            studentService.delete(id);
            kafkaProducerService.sendMessage("StudentDeleted:" + id);

            response.put("status", "success");
            response.put("message", "Student deleted successfully!");
            response.put("studentId", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            response.put("status", "error");
            response.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

}
