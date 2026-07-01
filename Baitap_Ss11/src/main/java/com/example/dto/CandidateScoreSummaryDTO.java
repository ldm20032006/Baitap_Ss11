package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateScoreSummaryDTO {

    private Long candidateId;
    private String candidateName;
    private String universityName;
    private List<RoundScoreDTO> roundScores;
    private Double finalScore; // Điểm tổng kết theo trọng số

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoundScoreDTO {
        private Long roundId;
        private String roundName;
        private Integer weight; // Trọng số (%)
        private Double averageScore; // Điểm trung bình của vòng này
    }
}
