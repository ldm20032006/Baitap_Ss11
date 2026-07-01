package com.example.repository;

import com.example.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByCandidateId(Long candidateId);

    List<Evaluation> findByContestRoundId(Long contestRoundId);

    List<Evaluation> findByCandidateIdAndContestRoundId(Long candidateId, Long contestRoundId);

    boolean existsByCandidateIdAndContestRoundIdAndJudgeName(Long candidateId, Long contestRoundId, String judgeName);
}
