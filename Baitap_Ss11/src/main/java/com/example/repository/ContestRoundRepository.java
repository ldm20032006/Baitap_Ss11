package com.example.repository;

import com.example.entity.ContestRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContestRoundRepository extends JpaRepository<ContestRound, Long> {
    boolean existsByName(String name);
}
