package com.studentm.controller;

import com.studentm.dto.StudentDTO;
import com.studentm.kafka.KafkaProducerService;
import com.studentm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @GetMapping
    @PreAuthorize("hasAuthority('STUDENT_READ')")
    public ResponseEntity<Page<StudentDTO>> getAllStudents(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<StudentDTO> students = studentService.getAllStudents(pageable);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('STUDENT_READ')")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long id) {
        StudentDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('STUDENT_READ')")
    public ResponseEntity<Page<StudentDTO>> searchStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) Long majorId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<StudentDTO> students = studentService.searchStudents(name, className, majorId, pageable);
        return ResponseEntity.ok(students);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('STUDENT_CREATE')")
    public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        StudentDTO createdStudent = studentService.createStudent(studentDTO);

        // 发送Kafka消息
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("id", createdStudent.getId());
        eventData.put("studentNumber", createdStudent.getStudentNumber());
        eventData.put("name", createdStudent.getName());
        eventData.put("createdBy", "system");
        kafkaProducerService.sendStudentEvent("STUDENT_CREATED", eventData);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('STUDENT_UPDATE')")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDTO studentDTO) {

        StudentDTO updatedStudent = studentService.updateStudent(id, studentDTO);

        // 发送Kafka消息
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("id", id);
        eventData.put("studentNumber", updatedStudent.getStudentNumber());
        eventData.put("updatedBy", "system");
        kafkaProducerService.sendStudentEvent("STUDENT_UPDATED", eventData);

        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('STUDENT_DELETE')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        StudentDTO deletedStudent = studentService.getStudentById(id);
        studentService.deleteStudent(id);

        // 发送Kafka消息
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("id", id);
        eventData.put("studentNumber", deletedStudent.getStudentNumber());
        eventData.put("name", deletedStudent.getName());
        eventData.put("deletedBy", "system");
        kafkaProducerService.sendStudentEvent("STUDENT_DELETED", eventData);

        return ResponseEntity.ok("学生删除成功");
    }

    @GetMapping("/count-by-major/{majorId}")
    @PreAuthorize("hasAuthority('STUDENT_READ')")
    public ResponseEntity<Long> countStudentsByMajor(@PathVariable Long majorId) {
        long count = studentService.countStudentsByMajor(majorId);
        return ResponseEntity.ok(count);
    }
}
