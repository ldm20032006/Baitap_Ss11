package com.example.controller;

import com.example.dto.CandidateRequestDTO;
import com.example.dto.CandidateResponseDTO;
import com.example.entity.CandidateStatus;
import com.example.dto.CandidateScoreSummaryDTO;
import com.example.service.CandidateService;
import com.example.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;
    private final EvaluationService evaluationService;

    @GetMapping
    public ResponseEntity<Page<CandidateResponseDTO>> getCandidates(
            @RequestParam(required = false) Long universityId,
            @RequestParam(required = false) CandidateStatus status,
            @RequestParam(required = false) String fullName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {

        String[] sortParts = sort.split(",");
        String sortField = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        return ResponseEntity.ok(candidateService.getCandidates(universityId, status, fullName, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateResponseDTO> getCandidateById(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidateById(id));
    }

    @PostMapping
    public ResponseEntity<CandidateResponseDTO> registerCandidate(
            @Valid @RequestBody CandidateRequestDTO candidateRequestDTO) {
        return new ResponseEntity<>(candidateService.registerCandidate(candidateRequestDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CandidateResponseDTO> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateRequestDTO candidateRequestDTO) {
        return ResponseEntity.ok(candidateService.updateCandidate(id, candidateRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CandidateResponseDTO> updateCandidateStatus(
            @PathVariable Long id,
            @RequestParam CandidateStatus status) {
        return ResponseEntity.ok(candidateService.updateStatus(id, status));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<CandidateScoreSummaryDTO> getCandidateSummary(@PathVariable Long id) {
        return ResponseEntity.ok(evaluationService.getCandidateScoreSummary(id));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<CandidateScoreSummaryDTO>> getLeaderboard() {
        return ResponseEntity.ok(evaluationService.getLeaderboard());
    }
}
