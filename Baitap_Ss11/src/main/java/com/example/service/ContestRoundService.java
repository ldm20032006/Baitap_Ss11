package com.example.service;

import com.example.dto.ContestRoundDTO;

import java.util.List;

public interface ContestRoundService {
    List<ContestRoundDTO> getAllRounds();
    ContestRoundDTO getRoundById(Long id);
    ContestRoundDTO createRound(ContestRoundDTO contestRoundDTO);
    ContestRoundDTO updateRound(Long id, ContestRoundDTO contestRoundDTO);
    void deleteRound(Long id);
}
