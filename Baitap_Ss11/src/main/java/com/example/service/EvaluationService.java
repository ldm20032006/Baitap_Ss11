package com.example.service;

import com.example.dto.CandidateScoreSummaryDTO;
import com.example.dto.EvaluationRequestDTO;
import com.example.dto.EvaluationResponseDTO;

import java.util.List;

public interface EvaluationService {
    List<EvaluationResponseDTO> getAllEvaluations(Long candidateId, Long roundId);
    EvaluationResponseDTO getEvaluationById(Long id);
    EvaluationResponseDTO submitEvaluation(EvaluationRequestDTO requestDTO);
    EvaluationResponseDTO updateEvaluation(Long id, EvaluationRequestDTO requestDTO);
    void deleteEvaluation(Long id);
    CandidateScoreSummaryDTO getCandidateScoreSummary(Long candidateId);
    List<CandidateScoreSummaryDTO> getLeaderboard();
}
