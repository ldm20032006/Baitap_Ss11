package com.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UniversityDTO {

    private Long id;

    @NotBlank(message = "Tên trường đại học không được để trống")
    private String name;

    @NotBlank(message = "Mã trường đại học không được để trống")
    @Size(max = 20, message = "Mã trường không được vượt quá 20 ký tự")
    private String code;

    private String logoUrl;

    private String website;
}
