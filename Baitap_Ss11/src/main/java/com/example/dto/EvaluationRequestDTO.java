package com.example.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationRequestDTO {

    @NotNull(message = "ID thí sinh không được để trống")
    private Long candidateId;

    @NotNull(message = "ID vòng thi không được để trống")
    private Long contestRoundId;

    @NotNull(message = "Điểm số không được để trống")
    @Min(value = 0, message = "Điểm số tối thiểu là 0.0")
    @Max(value = 10, message = "Điểm số tối đa là 10.0")
    private Double score;

    private String comments;

    @NotBlank(message = "Tên giám khảo không được để trống")
    private String judgeName;
}
