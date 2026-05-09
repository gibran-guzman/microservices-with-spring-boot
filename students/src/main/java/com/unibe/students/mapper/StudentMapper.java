package com.unibe.students.mapper;

import com.unibe.students.dto.StudentPatchRequestDTO;
import com.unibe.students.dto.StudentRequestDTO;
import com.unibe.students.dto.StudentResponseDTO;
import com.unibe.students.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public Student toEntity(StudentRequestDTO request) {
        return Student.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .age(request.age())
                .course(request.course())
                .build();
    }

    public StudentResponseDTO toResponse(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getAge(),
                student.getCourse(),
                student.getCreatedAt(),
                student.getUpdatedAt());
    }

    public void updateEntity(StudentRequestDTO request, Student student) {
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setAge(request.age());
        student.setCourse(request.course());
    }

    public void applyPatch(StudentPatchRequestDTO request, Student student) {
        if (request.firstName() != null) {
            student.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            student.setLastName(request.lastName());
        }
        if (request.email() != null) {
            student.setEmail(request.email());
        }
        if (request.age() != null) {
            student.setAge(request.age());
        }
        if (request.course() != null) {
            student.setCourse(request.course());
        }
    }
}
