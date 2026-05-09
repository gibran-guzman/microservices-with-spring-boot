package com.unibe.students.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record StudentResponseDTO(
        UUID id,
        String firstName,
        String lastName,
        String email,
        Integer age,
        String course,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
