package com.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "evaluations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"candidate_id", "contest_round_id", "judge_name"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_round_id", nullable = false)
    private ContestRound contestRound;

    @Column(nullable = false)
    private Double score; // Thang điểm (thường từ 0.0 đến 10.0)

    @Column(columnDefinition = "TEXT")
    private String comments; // Nhận xét từ giám khảo

    @Column(name = "judge_name", nullable = false)
    private String judgeName; // Tên giám khảo chấm điểm
}
