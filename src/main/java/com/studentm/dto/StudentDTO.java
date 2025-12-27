package com.studentm.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

@Data
public class StudentDTO {
    private Long id;

    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^[0-9]{10}$", message = "学号必须是10位数字")
    private String studentNumber;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    private LocalDate birthDate;

    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String address;

    private LocalDate enrollmentDate;

    private Long majorId;
    private String majorName;

    private String className;

    private LocalDate createdAt;
    private LocalDate updatedAt;
}
