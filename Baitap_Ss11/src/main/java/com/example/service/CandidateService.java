package com.example.service;

import com.example.dto.CandidateRequestDTO;
import com.example.dto.CandidateResponseDTO;
import com.example.entity.CandidateStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CandidateService {
    Page<CandidateResponseDTO> getCandidates(Long universityId, CandidateStatus status, String fullName, Pageable pageable);
    CandidateResponseDTO getCandidateById(Long id);
    CandidateResponseDTO registerCandidate(CandidateRequestDTO candidateRequestDTO);
    CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO candidateRequestDTO);
    CandidateResponseDTO updateStatus(Long id, CandidateStatus status);
    void deleteCandidate(Long id);
}
