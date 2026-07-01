package com.example.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestRoundDTO {

    private Long id;

    @NotBlank(message = "Tên vòng thi không được để trống")
    private String name;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "Trọng số điểm không được để trống")
    @Min(value = 1, message = "Trọng số tối thiểu là 1%")
    @Max(value = 100, message = "Trọng số tối đa là 100%")
    private Integer weight; // Ví dụ: 20 tương đương 20% tổng điểm
}
