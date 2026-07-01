package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationResponseDTO {

    private Long id;
    private Long candidateId;
    private String candidateName;
    private Long contestRoundId;
    private String contestRoundName;
    private Double score;
    private String comments;
    private String judgeName;
}
