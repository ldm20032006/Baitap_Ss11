package com.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "candidates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "student_id", nullable = false)
    private String studentId;

    private LocalDate dob;

    @Column(nullable = false)
    private String email;

    private String phone;

    private Double gpa;

    private Double height; // Chiều cao (cm)

    private Double weight; // Cân nặng (kg)

    private String major; // Chuyên ngành

    @Column(name = "profile_pic_url")
    private String profilePicUrl;

    @Column(columnDefinition = "TEXT")
    private String introduction; // Giới thiệu bản thân

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CandidateStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id", nullable = false)
    private University university;
}
