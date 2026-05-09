package com.unibe.students.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record StudentPatchRequestDTO(
        @Size(max = 100, message = "First name must not exceed 100 characters") String firstName,
        @Size(max = 100, message = "Last name must not exceed 100 characters") String lastName,
        @Email(message = "Email must be valid") @Size(max = 150, message = "Email must not exceed 150 characters") String email,
        @Min(value = 1, message = "Age must be greater than zero") Integer age,
        @Size(max = 120, message = "Course must not exceed 120 characters") String course) {
}
