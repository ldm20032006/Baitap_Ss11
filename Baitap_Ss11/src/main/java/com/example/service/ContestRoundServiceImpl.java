package com.example.service;

import com.example.dto.ContestRoundDTO;
import com.example.entity.ContestRound;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.ContestRoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContestRoundServiceImpl implements ContestRoundService {

    private final ContestRoundRepository contestRoundRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ContestRoundDTO> getAllRounds() {
        return contestRoundRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ContestRoundDTO getRoundById(Long id) {
        ContestRound round = contestRoundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vòng thi có ID: " + id));
        return convertToDTO(round);
    }

    @Override
    @Transactional
    public ContestRoundDTO createRound(ContestRoundDTO dto) {
        if (contestRoundRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Tên vòng thi đã tồn tại: " + dto.getName());
        }

        // Kiểm tra ràng buộc tổng trọng số điểm của tất cả các vòng không vượt quá 100%
        int currentTotalWeight = contestRoundRepository.findAll().stream()
                .mapToInt(ContestRound::getWeight)
                .sum();
        if (currentTotalWeight + dto.getWeight() > 100) {
            throw new BadRequestException("Tổng trọng số của tất cả các vòng thi vượt quá 100% (Trọng số hiện tại: " 
                    + currentTotalWeight + "%, thêm mới: " + dto.getWeight() + "%)");
        }

        ContestRound round = ContestRound.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .weight(dto.getWeight())
                .build();

        return convertToDTO(contestRoundRepository.save(round));
    }

    @Override
    @Transactional
    public ContestRoundDTO updateRound(Long id, ContestRoundDTO dto) {
        ContestRound round = contestRoundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vòng thi có ID: " + id));

        if (!round.getName().equals(dto.getName()) && contestRoundRepository.existsByName(dto.getName())) {
            throw new BadRequestException("Tên vòng thi đã tồn tại: " + dto.getName());
        }

        // Kiểm tra ràng buộc tổng trọng số loại trừ vòng thi hiện tại
        int otherRoundsTotalWeight = contestRoundRepository.findAll().stream()
                .filter(r -> !r.getId().equals(id))
                .mapToInt(ContestRound::getWeight)
                .sum();
        if (otherRoundsTotalWeight + dto.getWeight() > 100) {
            throw new BadRequestException("Tổng trọng số của tất cả các vòng thi vượt quá 100% (Các vòng khác: " 
                    + otherRoundsTotalWeight + "%, cập nhật mới: " + dto.getWeight() + "%)");
        }

        round.setName(dto.getName());
        round.setDescription(dto.getDescription());
        round.setStartDate(dto.getStartDate());
        round.setEndDate(dto.getEndDate());
        round.setWeight(dto.getWeight());

        return convertToDTO(contestRoundRepository.save(round));
    }

    @Override
    @Transactional
    public void deleteRound(Long id) {
        if (!contestRoundRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy vòng thi có ID: " + id);
        }
        contestRoundRepository.deleteById(id);
    }

    private ContestRoundDTO convertToDTO(ContestRound round) {
        return ContestRoundDTO.builder()
                .id(round.getId())
                .name(round.getName())
                .description(round.getDescription())
                .startDate(round.getStartDate())
                .endDate(round.getEndDate())
                .weight(round.getWeight())
                .build();
    }
}
