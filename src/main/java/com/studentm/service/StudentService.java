package com.studentm.service;

import com.studentm.dto.StudentDTO;
import com.studentm.model.Major;
import com.studentm.model.Student;
import com.studentm.repository.MajorRepository;
import com.studentm.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private MajorRepository majorRepository;

    public Page<StudentDTO> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public StudentDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("学生不存在，ID: " + id));
        return convertToDTO(student);
    }

    public Page<StudentDTO> searchStudents(String name, String className, Long majorId, Pageable pageable) {
        if (name != null) {
            return studentRepository.findByNameContaining(name, pageable)
                    .map(this::convertToDTO);
        } else if (className != null) {
            return studentRepository.findByClassName(className, pageable)
                    .map(this::convertToDTO);
        } else if (majorId != null) {
            return studentRepository.findByMajorId(majorId, pageable)
                    .map(this::convertToDTO);
        } else {
            return getAllStudents(pageable);
        }
    }

    public StudentDTO createStudent(StudentDTO studentDTO) {
        // 检查学号是否重复
        if (studentRepository.existsByStudentNumber(studentDTO.getStudentNumber())) {
            throw new IllegalArgumentException("学号已存在: " + studentDTO.getStudentNumber());
        }

        Student student = convertToEntity(studentDTO);
        student.setCreatedAt(LocalDate.now());
        student.setUpdatedAt(LocalDate.now());

        Student savedStudent = studentRepository.save(student);
        return convertToDTO(savedStudent);
    }

    public StudentDTO updateStudent(Long id, StudentDTO studentDTO) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("学生不存在，ID: " + id));

        // 检查学号是否被其他学生使用
        if (!existingStudent.getStudentNumber().equals(studentDTO.getStudentNumber()) &&
                studentRepository.existsByStudentNumber(studentDTO.getStudentNumber())) {
            throw new IllegalArgumentException("学号已存在: " + studentDTO.getStudentNumber());
        }

        updateEntityFromDTO(existingStudent, studentDTO);
        existingStudent.setUpdatedAt(LocalDate.now());

        Student updatedStudent = studentRepository.save(existingStudent);
        return convertToDTO(updatedStudent);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException("学生不存在，ID: " + id);
        }
        studentRepository.deleteById(id);
    }

    public long countStudentsByMajor(Long majorId) {
        return studentRepository.countByMajorId(majorId);
    }

    private StudentDTO convertToDTO(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setStudentNumber(student.getStudentNumber());
        dto.setName(student.getName());
        dto.setGender(student.getGender());
        dto.setBirthDate(student.getBirthDate());
        dto.setEmail(student.getEmail());
        dto.setPhone(student.getPhone());
        dto.setAddress(student.getAddress());
        dto.setEnrollmentDate(student.getEnrollmentDate());
        dto.setClassName(student.getClassName());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());

        if (student.getMajor() != null) {
            dto.setMajorId(student.getMajor().getId());
            dto.setMajorName(student.getMajor().getName());
        }

        return dto;
    }

    private Student convertToEntity(StudentDTO dto) {
        Student student = new Student();
        updateEntityFromDTO(student, dto);
        return student;
    }

    private void updateEntityFromDTO(Student student, StudentDTO dto) {
        student.setStudentNumber(dto.getStudentNumber());
        student.setName(dto.getName());
        student.setGender(dto.getGender());
        student.setBirthDate(dto.getBirthDate());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());
        student.setEnrollmentDate(dto.getEnrollmentDate());
        student.setClassName(dto.getClassName());

        if (dto.getMajorId() != null) {
            Major major = majorRepository.findById(dto.getMajorId())
                    .orElseThrow(() -> new EntityNotFoundException("专业不存在，ID: " + dto.getMajorId()));
            student.setMajor(major);
        }
    }
}
