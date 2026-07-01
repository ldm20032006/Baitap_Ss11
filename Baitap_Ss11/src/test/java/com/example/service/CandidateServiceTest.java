package com.example.service;

import com.example.dto.CandidateRequestDTO;
import com.example.dto.CandidateResponseDTO;
import com.example.entity.Candidate;
import com.example.entity.CandidateStatus;
import com.example.entity.University;
import com.example.exception.BadRequestException;
import com.example.repository.CandidateRepository;
import com.example.repository.UniversityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private UniversityRepository universityRepository;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private University university;
    private CandidateRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        university = University.builder()
                .id(1L)
                .name("Foreign Trade University")
                .code("FTU")
                .build();

        requestDTO = CandidateRequestDTO.builder()
                .fullName("Nguyen Van A")
                .studentId("SV001")
                .dob(LocalDate.of(2004, 1, 1))
                .email("vana@ftu.edu.vn")
                .phone("0987654321")
                .gpa(8.5)
                .height(180.0)
                .weight(75.0)
                .major("Kinh tế")
                .universityId(1L)
                .build();
    }

    @Test
    void registerCandidate_Success() {
        when(universityRepository.findById(1L)).thenReturn(Optional.of(university));
        when(candidateRepository.existsByStudentIdAndUniversityId("SV001", 1L)).thenReturn(false);
        when(candidateRepository.existsByEmail("vana@ftu.edu.vn")).thenReturn(false);

        Candidate savedCandidate = Candidate.builder()
                .id(1L)
                .fullName(requestDTO.getFullName())
                .studentId(requestDTO.getStudentId())
                .dob(requestDTO.getDob())
                .email(requestDTO.getEmail())
                .phone(requestDTO.getPhone())
                .gpa(requestDTO.getGpa())
                .height(requestDTO.getHeight())
                .weight(requestDTO.getWeight())
                .major(requestDTO.getMajor())
                .status(CandidateStatus.DRAFT)
                .university(university)
                .build();

        when(candidateRepository.save(any(Candidate.class))).thenReturn(savedCandidate);

        CandidateResponseDTO response = candidateService.registerCandidate(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Nguyen Van A", response.getFullName());
        assertEquals(CandidateStatus.DRAFT, response.getStatus());
        verify(candidateRepository, times(1)).save(any(Candidate.class));
    }

    @Test
    void registerCandidate_DuplicateStudentId_ThrowsBadRequest() {
        when(universityRepository.findById(1L)).thenReturn(Optional.of(university));
        when(candidateRepository.existsByStudentIdAndUniversityId("SV001", 1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> {
            candidateService.registerCandidate(requestDTO);
        });

        verify(candidateRepository, never()).save(any(Candidate.class));
    }
}
