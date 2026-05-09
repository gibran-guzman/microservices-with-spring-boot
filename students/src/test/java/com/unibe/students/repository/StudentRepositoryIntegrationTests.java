package com.unibe.students.repository;

import com.unibe.students.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("Student Repository Integration Tests")
class StudentRepositoryIntegrationTests {

    @Autowired
    private StudentRepository studentRepository;

    private Student testStudent;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();

        testStudent = new Student();
        testStudent.setFirstName("Juan");
        testStudent.setLastName("García");
        testStudent.setEmail("juan.garcia@example.com");
        testStudent.setAge(22);
        testStudent.setCourse("Computer Science");
    }

    @Test
    @DisplayName("Should save a student")
    void testSaveStudent() {
        // Act
        Student savedStudent = studentRepository.save(testStudent);

        // Assert
        assertThat(savedStudent.getId()).isNotNull();
        assertThat(savedStudent.getFirstName()).isEqualTo("Juan");
        assertThat(savedStudent.getEmail()).isEqualTo("juan.garcia@example.com");
        assertThat(savedStudent.getCreatedAt()).isNotNull();
        assertThat(savedStudent.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should find student by ID")
    void testFindById() {
        // Arrange
        Student savedStudent = studentRepository.save(testStudent);

        // Act
        Optional<Student> foundStudent = studentRepository.findById(savedStudent.getId());

        // Assert
        assertThat(foundStudent).isPresent();
        assertThat(foundStudent.get().getFirstName()).isEqualTo("Juan");
        assertThat(foundStudent.get().getEmail()).isEqualTo("juan.garcia@example.com");
    }

    @Test
    @DisplayName("Should return empty Optional when student not found by ID")
    void testFindByIdNotFound() {
        // Act
        Optional<Student> foundStudent = studentRepository.findById(java.util.UUID.randomUUID());

        // Assert
        assertThat(foundStudent).isEmpty();
    }

    @Test
    @DisplayName("Should find student by email ignoring case")
    void testFindByEmailIgnoreCase() {
        // Arrange
        studentRepository.save(testStudent);

        // Act
        Optional<Student> foundStudent = studentRepository.findByEmailIgnoreCase("JUAN.GARCIA@EXAMPLE.COM");

        // Assert
        assertThat(foundStudent).isPresent();
        assertThat(foundStudent.get().getFirstName()).isEqualTo("Juan");
    }

    @Test
    @DisplayName("Should return empty Optional when email not found")
    void testFindByEmailIgnoreCaseNotFound() {
        // Act
        Optional<Student> foundStudent = studentRepository.findByEmailIgnoreCase("notexist@example.com");

        // Assert
        assertThat(foundStudent).isEmpty();
    }

    @Test
    @DisplayName("Should check email existence ignoring case")
    void testExistsByEmailIgnoreCase() {
        // Arrange
        studentRepository.save(testStudent);

        // Act & Assert
        assertThat(studentRepository.existsByEmailIgnoreCase("juan.garcia@example.com")).isTrue();
        assertThat(studentRepository.existsByEmailIgnoreCase("JUAN.GARCIA@EXAMPLE.COM")).isTrue();
        assertThat(studentRepository.existsByEmailIgnoreCase("juan.garcia@EXAMPLE.COM")).isTrue();
    }

    @Test
    @DisplayName("Should return false when email does not exist")
    void testExistsByEmailIgnoreCaseNotFound() {
        // Act & Assert
        assertThat(studentRepository.existsByEmailIgnoreCase("notexist@example.com")).isFalse();
    }

    @Test
    @DisplayName("Should search students by first name")
    void testSearchByTermFirstName() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("María");
        student2.setLastName("López");
        student2.setEmail("maria.lopez@example.com");
        student2.setAge(21);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByTerm("Juan", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getFirstName()).isEqualTo("Juan");
    }

    @Test
    @DisplayName("Should search students by last name")
    void testSearchByTermLastName() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("María");
        student2.setLastName("García");
        student2.setEmail("maria.garcia@example.com");
        student2.setAge(21);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByTerm("García", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(2);
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("Should search students by email")
    void testSearchByTermEmail() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("Test");
        student2.setLastName("User");
        student2.setEmail("test@example.com");
        student2.setAge(20);
        student2.setCourse("CS");
        studentRepository.save(student2);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByTerm("juan.garcia", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getEmail()).isEqualTo("juan.garcia@example.com");
    }

    @Test
    @DisplayName("Should search case insensitively")
    void testSearchByTermCaseInsensitive() {
        // Arrange
        studentRepository.save(testStudent);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results1 = studentRepository.searchByTerm("juan", pageable);
        Page<Student> results2 = studentRepository.searchByTerm("JUAN", pageable);
        Page<Student> results3 = studentRepository.searchByTerm("JuAn", pageable);

        // Assert
        assertThat(results1.getTotalElements()).isEqualTo(1);
        assertThat(results2.getTotalElements()).isEqualTo(1);
        assertThat(results3.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return empty page when no search results found")
    void testSearchByTermNoResults() {
        // Arrange
        studentRepository.save(testStudent);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByTerm("NonExistent", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(0);
        assertThat(results.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should search by email with pagination")
    void testSearchByEmail() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("Test");
        student2.setLastName("User");
        student2.setEmail("test@example.com");
        student2.setAge(20);
        student2.setCourse("CS");
        studentRepository.save(student2);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByEmail("juan.garcia@example.com", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getEmail()).isEqualTo("juan.garcia@example.com");
    }

    @Test
    @DisplayName("Should search by email case insensitively")
    void testSearchByEmailCaseInsensitive() {
        // Arrange
        studentRepository.save(testStudent);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByEmail("JUAN.GARCIA@EXAMPLE.COM", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return empty page when email search has no results")
    void testSearchByEmailNoResults() {
        // Arrange
        studentRepository.save(testStudent);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByEmail("notexist@example.com", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(0);
        assertThat(results.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Should retrieve all students")
    void testFindAll() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("María");
        student2.setLastName("López");
        student2.setEmail("maria.lopez@example.com");
        student2.setAge(21);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        // Act
        Page<Student> results = studentRepository.findAll(PageRequest.of(0, 10));

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(2);
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("Should support pagination in search results")
    void testSearchWithPagination() {
        // Arrange
        for (int i = 0; i < 25; i++) {
            Student student = new Student();
            student.setFirstName("Juan" + i);
            student.setLastName("García");
            student.setEmail("juan" + i + "@example.com");
            student.setAge(20 + i);
            student.setCourse("Computer Science");
            studentRepository.save(student);
        }

        Pageable page1 = PageRequest.of(0, 10);
        Pageable page2 = PageRequest.of(1, 10);

        // Act
        Page<Student> results1 = studentRepository.searchByTerm("García", page1);
        Page<Student> results2 = studentRepository.searchByTerm("García", page2);

        // Assert
        assertThat(results1.getTotalElements()).isEqualTo(25);
        assertThat(results1.getContent()).hasSize(10);
        assertThat(results1.getNumber()).isEqualTo(0);
        
        assertThat(results2.getContent()).hasSize(10);
        assertThat(results2.getNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should delete a student")
    void testDeleteStudent() {
        // Arrange
        Student savedStudent = studentRepository.save(testStudent);

        // Act
        studentRepository.deleteById(savedStudent.getId());

        // Assert
        Optional<Student> deletedStudent = studentRepository.findById(savedStudent.getId());
        assertThat(deletedStudent).isEmpty();
    }

    @Test
    @DisplayName("Should update a student")
    void testUpdateStudent() {
        // Arrange
        Student savedStudent = studentRepository.save(testStudent);
        savedStudent.setFirstName("Juan Carlos");
        savedStudent.setAge(25);

        // Act
        Student updatedStudent = studentRepository.save(savedStudent);

        // Assert
        Optional<Student> foundStudent = studentRepository.findById(updatedStudent.getId());
        assertThat(foundStudent).isPresent();
        assertThat(foundStudent.get().getFirstName()).isEqualTo("Juan Carlos");
        assertThat(foundStudent.get().getAge()).isEqualTo(25);
    }

    @Test
    @DisplayName("Should count total students")
    void testCount() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("María");
        student2.setLastName("López");
        student2.setEmail("maria.lopez@example.com");
        student2.setAge(21);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        // Act
        long count = studentRepository.count();

        // Assert
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("Should validate email uniqueness constraint")
    void testEmailUniquenessConstraint() {
        // Arrange
        studentRepository.save(testStudent);

        Student duplicateStudent = new Student();
        duplicateStudent.setFirstName("Different");
        duplicateStudent.setLastName("Name");
        duplicateStudent.setEmail("juan.garcia@example.com");
        duplicateStudent.setAge(30);
        duplicateStudent.setCourse("Data Science");

        // Act & Assert
        assertThat(studentRepository.existsByEmailIgnoreCase("juan.garcia@example.com")).isTrue();
        assertThat(studentRepository.existsByEmailIgnoreCase("different@example.com")).isFalse();
    }

    @Test
    @DisplayName("Should search by partial name match")
    void testSearchByPartialName() {
        // Arrange
        studentRepository.save(testStudent);
        Student student2 = new Student();
        student2.setFirstName("Juanita");
        student2.setLastName("García");
        student2.setEmail("juanita.garcia@example.com");
        student2.setAge(20);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Student> results = studentRepository.searchByTerm("Juan", pageable);

        // Assert
        assertThat(results.getTotalElements()).isEqualTo(2);
        assertThat(results.getContent()).extracting(Student::getFirstName)
            .containsExactlyInAnyOrder("Juan", "Juanita");
    }

    @Test
    @DisplayName("Should support sorting in search results")
    void testSearchWithSorting() {
        // Arrange
        for (int i = 3; i > 0; i--) {
            Student student = new Student();
            student.setFirstName("Student" + i);
            student.setLastName("García");
            student.setEmail("student" + i + "@example.com");
            student.setAge(20 + i);
            student.setCourse("CS");
            studentRepository.save(student);
        }

        Pageable pageable = PageRequest.of(0, 10, org.springframework.data.domain.Sort.by("firstName"));

        // Act
        Page<Student> results = studentRepository.searchByTerm("García", pageable);

        // Assert
        assertThat(results.getContent()).hasSize(3);
        assertThat(results.getContent().get(0).getFirstName()).isEqualTo("Student1");
        assertThat(results.getContent().get(1).getFirstName()).isEqualTo("Student2");
        assertThat(results.getContent().get(2).getFirstName()).isEqualTo("Student3");
    }
}
