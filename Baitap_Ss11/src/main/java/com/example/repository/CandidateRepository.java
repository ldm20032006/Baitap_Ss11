package com.example.repository;

import com.example.entity.Candidate;
import com.example.entity.CandidateStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    @Query("SELECT c FROM Candidate c JOIN FETCH c.university WHERE " +
           "(:universityId IS NULL OR c.university.id = :universityId) AND " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:fullName IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :fullName, '%')))")
    Page<Candidate> findWithFilters(
            @Param("universityId") Long universityId,
            @Param("status") CandidateStatus status,
            @Param("fullName") String fullName,
            Pageable pageable
    );

    boolean existsByStudentIdAndUniversityId(String studentId, Long universityId);
    
    boolean existsByEmail(String email);
}
