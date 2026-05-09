package com.unibe.students.service.impl;

import com.unibe.students.dto.StudentPatchRequestDTO;
import com.unibe.students.dto.StudentRequestDTO;
import com.unibe.students.dto.StudentResponseDTO;
import com.unibe.students.entity.Student;
import com.unibe.students.exception.BadRequestException;
import com.unibe.students.exception.ConflictException;
import com.unibe.students.exception.ResourceNotFoundException;
import com.unibe.students.mapper.StudentMapper;
import com.unibe.students.repository.StudentRepository;
import com.unibe.students.service.StudentService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponseDTO> findAll(Pageable pageable) {
        return studentRepository.findAll(pageable).map(studentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO findById(UUID id) {
        return studentMapper.toResponse(getStudentOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponseDTO> search(String name, String email, Pageable pageable) {
        boolean hasName = StringUtils.hasText(name);
        boolean hasEmail = StringUtils.hasText(email);

        if (!hasName && !hasEmail) {
            throw new BadRequestException("Provide either name or email to search.");
        }
        if (hasName && hasEmail) {
            throw new BadRequestException("Provide only one search parameter: name or email.");
        }

        Page<Student> students = hasName
                ? studentRepository.searchByTerm(name.trim(), pageable)
                : studentRepository.searchByEmail(email.trim(), pageable);

        return students.map(studentMapper::toResponse);
    }

    @Override
    public StudentResponseDTO create(StudentRequestDTO request) {
        ensureEmailIsUnique(request.email(), null);
        Student student = studentMapper.toEntity(request);
        Student savedStudent = studentRepository.save(student);
        return studentMapper.toResponse(savedStudent);
    }

    @Override
    public StudentResponseDTO update(UUID id, StudentRequestDTO request) {
        Student student = getStudentOrThrow(id);
        ensureEmailIsUnique(request.email(), id);
        studentMapper.updateEntity(request, student);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public StudentResponseDTO patch(UUID id, StudentPatchRequestDTO request) {
        Student student = getStudentOrThrow(id);
        if (StringUtils.hasText(request.email())) {
            ensureEmailIsUnique(request.email(), id);
        }
        studentMapper.applyPatch(request, student);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public void delete(UUID id) {
        Student student = getStudentOrThrow(id);
        studentRepository.delete(student);
    }

    private Student getStudentOrThrow(UUID id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student with id %s was not found".formatted(id)));
    }

    private void ensureEmailIsUnique(String email, UUID currentId) {
        studentRepository.findByEmailIgnoreCase(email)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ConflictException("Student with email %s already exists".formatted(email));
                });
    }
}
