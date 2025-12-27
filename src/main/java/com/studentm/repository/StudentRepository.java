package com.studentm.repository;

import com.studentm.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNumber(String studentNumber);

    boolean existsByStudentNumber(String studentNumber);

    Page<Student> findByNameContaining(String name, Pageable pageable);

    Page<Student> findByClassName(String className, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.major.id = :majorId")
    Page<Student> findByMajorId(@Param("majorId") Long majorId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.major.id = :majorId")
    long countByMajorId(@Param("majorId") Long majorId);
}
