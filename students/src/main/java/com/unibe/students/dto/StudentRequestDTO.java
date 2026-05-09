package com.unibe.students.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequestDTO(
        @NotBlank(message = "First name is required") @Size(max = 100, message = "First name must not exceed 100 characters") String firstName,
        @NotBlank(message = "Last name is required") @Size(max = 100, message = "Last name must not exceed 100 characters") String lastName,
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") @Size(max = 150, message = "Email must not exceed 150 characters") String email,
        @NotNull(message = "Age is required") @Min(value = 1, message = "Age must be greater than zero") Integer age,
        @NotBlank(message = "Course is required") @Size(max = 120, message = "Course must not exceed 120 characters") String course) {
}
