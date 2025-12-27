package com.studentm.repository;

import com.studentm.model.Major;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MajorRepository extends JpaRepository<Major, Long> {

    Optional<Major> findByCode(String code);

    Optional<Major> findByName(String name);

    boolean existsByCode(String code);

    boolean existsByName(String name);
}