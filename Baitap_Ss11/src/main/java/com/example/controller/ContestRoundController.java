package com.example.controller;

import com.example.dto.ContestRoundDTO;
import com.example.service.ContestRoundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rounds")
@RequiredArgsConstructor
public class ContestRoundController {

    private final ContestRoundService contestRoundService;

    @GetMapping
    public ResponseEntity<List<ContestRoundDTO>> getAllRounds() {
        return ResponseEntity.ok(contestRoundService.getAllRounds());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContestRoundDTO> getRoundById(@PathVariable Long id) {
        return ResponseEntity.ok(contestRoundService.getRoundById(id));
    }

    @PostMapping
    public ResponseEntity<ContestRoundDTO> createRound(@Valid @RequestBody ContestRoundDTO contestRoundDTO) {
        return new ResponseEntity<>(contestRoundService.createRound(contestRoundDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContestRoundDTO> updateRound(
            @PathVariable Long id,
            @Valid @RequestBody ContestRoundDTO contestRoundDTO) {
        return ResponseEntity.ok(contestRoundService.updateRound(id, contestRoundDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRound(@PathVariable Long id) {
        contestRoundService.deleteRound(id);
        return ResponseEntity.noContent().build();
    }
}
