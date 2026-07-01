package com.example.repository;

import com.example.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniversityRepository extends JpaRepository<University, Long> {
    Optional<University> findByCode(String code);
    boolean existsByCode(String code);
    boolean existsByName(String name);
}
