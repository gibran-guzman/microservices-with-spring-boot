package com.unibe.students.service;

import com.unibe.students.dto.StudentPatchRequestDTO;
import com.unibe.students.dto.StudentRequestDTO;
import com.unibe.students.dto.StudentResponseDTO;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    Page<StudentResponseDTO> findAll(Pageable pageable);

    StudentResponseDTO findById(UUID id);

    Page<StudentResponseDTO> search(String name, String email, Pageable pageable);

    StudentResponseDTO create(StudentRequestDTO request);

    StudentResponseDTO update(UUID id, StudentRequestDTO request);

    StudentResponseDTO patch(UUID id, StudentPatchRequestDTO request);

    void delete(UUID id);
}
