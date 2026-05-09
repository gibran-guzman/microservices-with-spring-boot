package com.unibe.students.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unibe.students.dto.StudentPatchRequestDTO;
import com.unibe.students.dto.StudentRequestDTO;
import com.unibe.students.entity.Student;
import com.unibe.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("Student Controller Integration Tests")
class StudentControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID studentId;
    private StudentRequestDTO validStudentRequest;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();

        validStudentRequest = new StudentRequestDTO(
            "Juan",
            "García",
            "juan.garcia@example.com",
            22,
            "Computer Science"
        );
    }

    @Test
    @DisplayName("GET /api/v1/students - Should return paginated list of students")
    void testGetAllStudents() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Test");
        student.setLastName("User");
        student.setEmail("test@example.com");
        student.setAge(20);
        student.setCourse("CS");
        studentRepository.save(student);

        // Act & Assert
        mockMvc.perform(get("/api/v1/students")
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.totalElements", equalTo(1)))
            .andExpect(jsonPath("$.content[0].firstName", equalTo("Test")))
            .andExpect(jsonPath("$.content[0].email", equalTo("test@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/students?page=0&size=10 - Should support pagination")
    void testGetAllStudentsWithPagination() throws Exception {
        // Arrange
        for (int i = 0; i < 25; i++) {
            Student student = new Student();
            student.setFirstName("Student" + i);
            student.setLastName("Test");
            student.setEmail("student" + i + "@example.com");
            student.setAge(20 + i);
            student.setCourse("CS");
            studentRepository.save(student);
        }

        // Act & Assert
        mockMvc.perform(get("/api/v1/students")
                .param("page", "0")
                .param("size", "10")
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(10)))
            .andExpect(jsonPath("$.totalElements", equalTo(25)))
            .andExpect(jsonPath("$.totalPages", equalTo(3)))
            .andExpect(jsonPath("$.number", equalTo(0)))
            .andExpect(jsonPath("$.size", equalTo(10)));
    }

    @Test
    @DisplayName("GET /api/v1/students/{id} - Should return student by ID")
    void testGetStudentById() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Juan");
        student.setLastName("García");
        student.setEmail("juan.garcia@example.com");
        student.setAge(22);
        student.setCourse("Computer Science");
        Student savedStudent = studentRepository.save(student);
        studentId = savedStudent.getId();

        // Act & Assert
        mockMvc.perform(get("/api/v1/students/" + studentId)
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", equalTo(studentId.toString())))
            .andExpect(jsonPath("$.firstName", equalTo("Juan")))
            .andExpect(jsonPath("$.lastName", equalTo("García")))
            .andExpect(jsonPath("$.email", equalTo("juan.garcia@example.com")))
            .andExpect(jsonPath("$.age", equalTo(22)))
            .andExpect(jsonPath("$.course", equalTo("Computer Science")))
            .andExpect(jsonPath("$.createdAt", notNullValue()))
            .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    @DisplayName("GET /api/v1/students/{id} - Should return 404 when student not found")
    void testGetStudentByIdNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/v1/students/" + UUID.randomUUID())
                .contentType("application/json"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", equalTo(404)))
            .andExpect(jsonPath("$.error", equalTo("Not Found")))
            .andExpect(jsonPath("$.message", containsString("was not found")));
    }

    @Test
    @DisplayName("GET /api/v1/students/search?name=Juan - Should search students by name")
    void testSearchStudentsByName() throws Exception {
        // Arrange
        Student student1 = new Student();
        student1.setFirstName("Juan");
        student1.setLastName("García");
        student1.setEmail("juan.garcia@example.com");
        student1.setAge(22);
        student1.setCourse("Computer Science");
        studentRepository.save(student1);

        Student student2 = new Student();
        student2.setFirstName("María");
        student2.setLastName("López");
        student2.setEmail("maria.lopez@example.com");
        student2.setAge(21);
        student2.setCourse("Engineering");
        studentRepository.save(student2);

        // Act & Assert
        mockMvc.perform(get("/api/v1/students/search")
                .param("name", "Juan")
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.totalElements", equalTo(1)))
            .andExpect(jsonPath("$.content[0].firstName", equalTo("Juan")));
    }

    @Test
    @DisplayName("GET /api/v1/students/search?email=test@example.com - Should search students by email")
    void testSearchStudentsByEmail() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Test");
        student.setLastName("User");
        student.setEmail("test@example.com");
        student.setAge(20);
        student.setCourse("CS");
        studentRepository.save(student);

        // Act & Assert
        mockMvc.perform(get("/api/v1/students/search")
                .param("email", "test@example.com")
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.totalElements", equalTo(1)))
            .andExpect(jsonPath("$.content[0].email", equalTo("test@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/students/search - Should return 400 when both name and email provided")
    void testSearchWithBothParameters() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/v1/students/search")
                .param("name", "Juan")
                .param("email", "juan@example.com")
                .contentType("application/json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", equalTo(400)))
            .andExpect(jsonPath("$.message", containsString("only one search parameter")));
    }

    @Test
    @DisplayName("POST /api/v1/students - Should create a new student")
    void testCreateStudent() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/v1/students")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(validStudentRequest)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", notNullValue()))
            .andExpect(jsonPath("$.firstName", equalTo("Juan")))
            .andExpect(jsonPath("$.lastName", equalTo("García")))
            .andExpect(jsonPath("$.email", equalTo("juan.garcia@example.com")))
            .andExpect(jsonPath("$.age", equalTo(22)))
            .andExpect(jsonPath("$.course", equalTo("Computer Science")))
            .andExpect(jsonPath("$.createdAt", notNullValue()))
            .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/v1/students - Should return 400 for invalid email")
    void testCreateStudentWithInvalidEmail() throws Exception {
        // Arrange
        StudentRequestDTO invalidRequest = new StudentRequestDTO(
            "Juan",
            "García",
            "invalid-email",
            22,
            "Computer Science"
        );

        // Act & Assert
        mockMvc.perform(post("/api/v1/students")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", equalTo(400)))
            .andExpect(jsonPath("$.details", hasItem(containsString("email"))));
    }

    @Test
    @DisplayName("POST /api/v1/students - Should return 400 for missing required fields")
    void testCreateStudentWithMissingFields() throws Exception {
        // Arrange
        String invalidJson = "{\"firstName\":\"Juan\",\"age\":22}";

        // Act & Assert
        mockMvc.perform(post("/api/v1/students")
                .contentType("application/json")
                .content(invalidJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", equalTo(400)));
    }

    @Test
    @DisplayName("POST /api/v1/students - Should return 409 for duplicate email")
    void testCreateStudentWithDuplicateEmail() throws Exception {
        // Arrange
        Student existingStudent = new Student();
        existingStudent.setFirstName("Existing");
        existingStudent.setLastName("User");
        existingStudent.setEmail("juan.garcia@example.com");
        existingStudent.setAge(25);
        existingStudent.setCourse("Engineering");
        studentRepository.save(existingStudent);

        // Act & Assert
        mockMvc.perform(post("/api/v1/students")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(validStudentRequest)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", equalTo(409)))
            .andExpect(jsonPath("$.error", equalTo("Conflict")))
            .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    @DisplayName("PUT /api/v1/students/{id} - Should fully update an existing student")
    void testUpdateStudent() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Juan");
        student.setLastName("García");
        student.setEmail("juan.garcia@example.com");
        student.setAge(22);
        student.setCourse("Computer Science");
        Student savedStudent = studentRepository.save(student);
        studentId = savedStudent.getId();

        StudentRequestDTO updateRequest = new StudentRequestDTO(
            "Juan Carlos",
            "García Gómez",
            "juancarlos.garcia@example.com",
            23,
            "Software Engineering"
        );

        // Act & Assert
        mockMvc.perform(put("/api/v1/students/" + studentId)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(updateRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", equalTo(studentId.toString())))
            .andExpect(jsonPath("$.firstName", equalTo("Juan Carlos")))
            .andExpect(jsonPath("$.lastName", equalTo("García Gómez")))
            .andExpect(jsonPath("$.email", equalTo("juancarlos.garcia@example.com")))
            .andExpect(jsonPath("$.age", equalTo(23)))
            .andExpect(jsonPath("$.course", equalTo("Software Engineering")));
    }

    @Test
    @DisplayName("PUT /api/v1/students/{id} - Should return 404 when student not found")
    void testUpdateStudentNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(put("/api/v1/students/" + UUID.randomUUID())
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(validStudentRequest)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", equalTo(404)));
    }

    @Test
    @DisplayName("PUT /api/v1/students/{id} - Should return 409 when updating to duplicate email")
    void testUpdateStudentWithDuplicateEmail() throws Exception {
        // Arrange
        Student student1 = new Student();
        student1.setFirstName("Student1");
        student1.setLastName("One");
        student1.setEmail("student1@example.com");
        student1.setAge(20);
        student1.setCourse("CS");
        Student savedStudent1 = studentRepository.save(student1);

        Student student2 = new Student();
        student2.setFirstName("Student2");
        student2.setLastName("Two");
        student2.setEmail("student2@example.com");
        student2.setAge(21);
        student2.setCourse("DS");
        Student savedStudent2 = studentRepository.save(student2);

        StudentRequestDTO updateRequest = new StudentRequestDTO(
            "Updated",
            "Student",
            "student1@example.com",
            22,
            "Engineering"
        );

        // Act & Assert
        mockMvc.perform(put("/api/v1/students/" + savedStudent2.getId())
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(updateRequest)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", equalTo(409)));
    }

    @Test
    @DisplayName("PATCH /api/v1/students/{id} - Should partially update a student")
    void testPatchStudent() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Juan");
        student.setLastName("García");
        student.setEmail("juan.garcia@example.com");
        student.setAge(22);
        student.setCourse("Computer Science");
        Student savedStudent = studentRepository.save(student);
        studentId = savedStudent.getId();

        StudentPatchRequestDTO patchRequest = new StudentPatchRequestDTO(
            null,
            null,
            null,
            25,
            "Advanced Engineering"
        );

        // Act & Assert
        mockMvc.perform(patch("/api/v1/students/" + studentId)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(patchRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", equalTo(studentId.toString())))
            .andExpect(jsonPath("$.firstName", equalTo("Juan")))
            .andExpect(jsonPath("$.lastName", equalTo("García")))
            .andExpect(jsonPath("$.email", equalTo("juan.garcia@example.com")))
            .andExpect(jsonPath("$.age", equalTo(25)))
            .andExpect(jsonPath("$.course", equalTo("Advanced Engineering")));
    }

    @Test
    @DisplayName("PATCH /api/v1/students/{id} - Should return 404 when student not found")
    void testPatchStudentNotFound() throws Exception {
        // Arrange
        StudentPatchRequestDTO patchRequest = new StudentPatchRequestDTO(
            null,
            null,
            null,
            25,
            null
        );

        // Act & Assert
        mockMvc.perform(patch("/api/v1/students/" + UUID.randomUUID())
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(patchRequest)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", equalTo(404)));
    }

    @Test
    @DisplayName("DELETE /api/v1/students/{id} - Should delete a student and return 204")
    void testDeleteStudent() throws Exception {
        // Arrange
        Student student = new Student();
        student.setFirstName("Juan");
        student.setLastName("García");
        student.setEmail("juan.garcia@example.com");
        student.setAge(22);
        student.setCourse("Computer Science");
        Student savedStudent = studentRepository.save(student);
        studentId = savedStudent.getId();

        // Act & Assert
        mockMvc.perform(delete("/api/v1/students/" + studentId)
                .contentType("application/json"))
            .andExpect(status().isNoContent());

        // Verify student is deleted
        mockMvc.perform(get("/api/v1/students/" + studentId)
                .contentType("application/json"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/v1/students/{id} - Should return 404 when student not found")
    void testDeleteStudentNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/v1/students/" + UUID.randomUUID())
                .contentType("application/json"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", equalTo(404)));
    }

    @Test
    @DisplayName("Validate error response structure")
    void testErrorResponseStructure() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/v1/students/" + UUID.randomUUID())
                .contentType("application/json"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.timestamp", notNullValue()))
            .andExpect(jsonPath("$.status", notNullValue()))
            .andExpect(jsonPath("$.error", notNullValue()))
            .andExpect(jsonPath("$.message", notNullValue()))
            .andExpect(jsonPath("$.path", notNullValue()))
            .andExpect(jsonPath("$.details", isA(java.util.ArrayList.class)));
    }
}
