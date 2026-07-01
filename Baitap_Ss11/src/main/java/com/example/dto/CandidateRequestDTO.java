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
public class CandidateRequestDTO {

    @NotBlank(message = "Họ và tên không được để trống")
    private String fullName;

    @NotBlank(message = "Mã số sinh viên không được để trống")
    private String studentId;

    @NotNull(message = "Ngày sinh không được để trống")
    @Past(message = "Ngày sinh phải là một ngày trong quá khứ")
    private LocalDate dob;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)[35789][0-9]{8}$", message = "Số điện thoại không đúng định dạng Việt Nam (ví dụ: 0987654321)")
    private String phone;

    @NotNull(message = "GPA không được để trống")
    @Min(value = 0, message = "GPA không được nhỏ hơn 0")
    @Max(value = 10, message = "GPA không được lớn hơn 10")
    private Double gpa;

    @NotNull(message = "Chiều cao không được để trống")
    @Min(value = 150, message = "Chiều cao tối thiểu là 150 cm")
    @Max(value = 250, message = "Chiều cao tối đa là 250 cm")
    private Double height;

    @NotNull(message = "Cân nặng không được để trống")
    @Min(value = 40, message = "Cân nặng tối thiểu là 40 kg")
    @Max(value = 150, message = "Cân nặng tối đa là 150 kg")
    private Double weight;

    private String major;

    private String profilePicUrl;

    private String introduction;

    @NotNull(message = "Mã ID trường đại học không được để trống")
    private Long universityId;
}
