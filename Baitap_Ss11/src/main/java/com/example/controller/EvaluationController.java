package com.example.controller;

import com.example.dto.EvaluationRequestDTO;
import com.example.dto.EvaluationResponseDTO;
import com.example.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @GetMapping
    public ResponseEntity<List<EvaluationResponseDTO>> getAllEvaluations(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long roundId) {
        return ResponseEntity.ok(evaluationService.getAllEvaluations(candidateId, roundId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EvaluationResponseDTO> getEvaluationById(@PathVariable Long id) {
        return ResponseEntity.ok(evaluationService.getEvaluationById(id));
    }

    @PostMapping
    public ResponseEntity<EvaluationResponseDTO> submitEvaluation(
            @Valid @RequestBody EvaluationRequestDTO requestDTO) {
        return new ResponseEntity<>(evaluationService.submitEvaluation(requestDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EvaluationResponseDTO> updateEvaluation(
            @PathVariable Long id,
            @Valid @RequestBody EvaluationRequestDTO requestDTO) {
        return ResponseEntity.ok(evaluationService.updateEvaluation(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvaluation(@PathVariable Long id) {
        evaluationService.deleteEvaluation(id);
        return ResponseEntity.noContent().build();
    }
}
