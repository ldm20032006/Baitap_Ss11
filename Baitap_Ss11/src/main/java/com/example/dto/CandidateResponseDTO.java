package com.example.dto;

import com.example.entity.CandidateStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateResponseDTO {

    private Long id;
    private String fullName;
    private String studentId;
    private LocalDate dob;
    private String email;
    private String phone;
    private Double gpa;
    private Double height;
    private Double weight;
    private String major;
    private String profilePicUrl;
    private String introduction;
    private CandidateStatus status;
    private UniversityDTO university;
}
