package com.example.service;

import com.example.dto.CandidateRequestDTO;
import com.example.dto.CandidateResponseDTO;
import com.example.dto.UniversityDTO;
import com.example.entity.Candidate;
import com.example.entity.CandidateStatus;
import com.example.entity.University;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.CandidateRepository;
import com.example.repository.UniversityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final UniversityRepository universityRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponseDTO> getCandidates(Long universityId, CandidateStatus status, String fullName, Pageable pageable) {
        return candidateRepository.findWithFilters(universityId, status, fullName, pageable)
                .map(this::convertToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponseDTO getCandidateById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + id));
        return convertToResponseDTO(candidate);
    }

    @Override
    @Transactional
    public CandidateResponseDTO registerCandidate(CandidateRequestDTO candidateRequestDTO) {
        University university = universityRepository.findById(candidateRequestDTO.getUniversityId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy trường đại học có ID: " + candidateRequestDTO.getUniversityId()));

        if (candidateRepository.existsByStudentIdAndUniversityId(candidateRequestDTO.getStudentId(), university.getId())) {
            throw new BadRequestException("Mã số sinh viên " + candidateRequestDTO.getStudentId() + " đã tồn tại ở trường " + university.getName());
        }

        if (candidateRepository.existsByEmail(candidateRequestDTO.getEmail())) {
            throw new BadRequestException("Email đã được sử dụng bởi thí sinh khác: " + candidateRequestDTO.getEmail());
        }

        Candidate candidate = Candidate.builder()
                .fullName(candidateRequestDTO.getFullName())
                .studentId(candidateRequestDTO.getStudentId())
                .dob(candidateRequestDTO.getDob())
                .email(candidateRequestDTO.getEmail())
                .phone(candidateRequestDTO.getPhone())
                .gpa(candidateRequestDTO.getGpa())
                .height(candidateRequestDTO.getHeight())
                .weight(candidateRequestDTO.getWeight())
                .major(candidateRequestDTO.getMajor())
                .profilePicUrl(candidateRequestDTO.getProfilePicUrl())
                .introduction(candidateRequestDTO.getIntroduction())
                .status(CandidateStatus.DRAFT) // Hồ sơ mới đăng ký mặc định là DRAFT
                .university(university)
                .build();

        return convertToResponseDTO(candidateRepository.save(candidate));
    }

    @Override
    @Transactional
    public CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO candidateRequestDTO) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + id));

        University university = universityRepository.findById(candidateRequestDTO.getUniversityId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy trường đại học có ID: " + candidateRequestDTO.getUniversityId()));

        // Kiểm tra tính duy nhất của studentId tại trường đại học đó khi thay đổi trường/MSSV
        if ((!candidate.getStudentId().equals(candidateRequestDTO.getStudentId()) || !candidate.getUniversity().getId().equals(university.getId()))
                && candidateRepository.existsByStudentIdAndUniversityId(candidateRequestDTO.getStudentId(), university.getId())) {
            throw new BadRequestException("Mã số sinh viên " + candidateRequestDTO.getStudentId() + " đã tồn tại ở trường " + university.getName());
        }

        // Kiểm tra tính duy nhất của email khi cập nhật
        if (!candidate.getEmail().equalsIgnoreCase(candidateRequestDTO.getEmail()) && candidateRepository.existsByEmail(candidateRequestDTO.getEmail())) {
            throw new BadRequestException("Email đã được sử dụng bởi thí sinh khác: " + candidateRequestDTO.getEmail());
        }

        candidate.setFullName(candidateRequestDTO.getFullName());
        candidate.setStudentId(candidateRequestDTO.getStudentId());
        candidate.setDob(candidateRequestDTO.getDob());
        candidate.setEmail(candidateRequestDTO.getEmail());
        candidate.setPhone(candidateRequestDTO.getPhone());
        candidate.setGpa(candidateRequestDTO.getGpa());
        candidate.setHeight(candidateRequestDTO.getHeight());
        candidate.setWeight(candidateRequestDTO.getWeight());
        candidate.setMajor(candidateRequestDTO.getMajor());
        candidate.setProfilePicUrl(candidateRequestDTO.getProfilePicUrl());
        candidate.setIntroduction(candidateRequestDTO.getIntroduction());
        candidate.setUniversity(university);

        return convertToResponseDTO(candidateRepository.save(candidate));
    }

    @Override
    @Transactional
    public CandidateResponseDTO updateStatus(Long id, CandidateStatus status) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + id));

        candidate.setStatus(status);
        return convertToResponseDTO(candidateRepository.save(candidate));
    }

    @Override
    @Transactional
    public void deleteCandidate(Long id) {
        if (!candidateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + id);
        }
        candidateRepository.deleteById(id);
    }

    private CandidateResponseDTO convertToResponseDTO(Candidate candidate) {
        UniversityDTO uniDTO = UniversityDTO.builder()
                .id(candidate.getUniversity().getId())
                .name(candidate.getUniversity().getName())
                .code(candidate.getUniversity().getCode())
                .logoUrl(candidate.getUniversity().getLogoUrl())
                .website(candidate.getUniversity().getWebsite())
                .build();

        return CandidateResponseDTO.builder()
                .id(candidate.getId())
                .fullName(candidate.getFullName())
                .studentId(candidate.getStudentId())
                .dob(candidate.getDob())
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .gpa(candidate.getGpa())
                .height(candidate.getHeight())
                .weight(candidate.getWeight())
                .major(candidate.getMajor())
                .profilePicUrl(candidate.getProfilePicUrl())
                .introduction(candidate.getIntroduction())
                .status(candidate.getStatus())
                .university(uniDTO)
                .build();
    }
}
