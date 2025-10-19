package com.example.controller;

import com.example.entity.Teacher;
import com.example.repository.UserRepository;
import com.example.service.KafkaProducerService;
import com.example.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teachers")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private KafkaProducerService kafkaProducerService;

    @GetMapping
    public ResponseEntity<List<Teacher>> getAll() {
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Teacher> getById(@PathVariable Long id) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(teacher);
    }

    @PostMapping("/save")
    public ResponseEntity<Teacher> create(@RequestBody Teacher request) {
        userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Teacher saved = teacherService.create(request);
        kafkaProducerService.sendMessage("TeacherCreated:" + saved.getId());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Teacher> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        return ResponseEntity.ok(teacherService.update(id, teacher));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTeacher(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            teacherService.delete(id);
            kafkaProducerService.sendMessage("TeacherDeleted:" + id);

            response.put("status", "success");
            response.put("message", "Teacher deleted successfully!");
            response.put("teacherId", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            response.put("status", "error");
            response.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

}
