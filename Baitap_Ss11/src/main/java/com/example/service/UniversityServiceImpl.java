package com.example.service;

import com.example.dto.UniversityDTO;
import com.example.entity.University;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.UniversityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UniversityServiceImpl implements UniversityService {

    private final UniversityRepository universityRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UniversityDTO> getAllUniversities() {
        return universityRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UniversityDTO getUniversityById(Long id) {
        University university = universityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy trường đại học có ID: " + id));
        return convertToDTO(university);
    }

    @Override
    @Transactional
    public UniversityDTO createUniversity(UniversityDTO universityDTO) {
        if (universityRepository.existsByCode(universityDTO.getCode())) {
            throw new BadRequestException("Mã trường đại học đã tồn tại: " + universityDTO.getCode());
        }
        if (universityRepository.existsByName(universityDTO.getName())) {
            throw new BadRequestException("Tên trường đại học đã tồn tại: " + universityDTO.getName());
        }

        University university = University.builder()
                .name(universityDTO.getName())
                .code(universityDTO.getCode())
                .logoUrl(universityDTO.getLogoUrl())
                .website(universityDTO.getWebsite())
                .build();

        return convertToDTO(universityRepository.save(university));
    }

    @Override
    @Transactional
    public UniversityDTO updateUniversity(Long id, UniversityDTO universityDTO) {
        University university = universityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy trường đại học có ID: " + id));

        if (!university.getCode().equals(universityDTO.getCode()) && universityRepository.existsByCode(universityDTO.getCode())) {
            throw new BadRequestException("Mã trường đại học đã tồn tại: " + universityDTO.getCode());
        }
        if (!university.getName().equals(universityDTO.getName()) && universityRepository.existsByName(universityDTO.getName())) {
            throw new BadRequestException("Tên trường đại học đã tồn tại: " + universityDTO.getName());
        }

        university.setName(universityDTO.getName());
        university.setCode(universityDTO.getCode());
        university.setLogoUrl(universityDTO.getLogoUrl());
        university.setWebsite(universityDTO.getWebsite());

        return convertToDTO(universityRepository.save(university));
    }

    @Override
    @Transactional
    public void deleteUniversity(Long id) {
        if (!universityRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy trường đại học có ID: " + id);
        }
        universityRepository.deleteById(id);
    }

    private UniversityDTO convertToDTO(University university) {
        return UniversityDTO.builder()
                .id(university.getId())
                .name(university.getName())
                .code(university.getCode())
                .logoUrl(university.getLogoUrl())
                .website(university.getWebsite())
                .build();
    }
}
