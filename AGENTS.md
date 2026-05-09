# AGENTS.md - Student Management Microservice

## Overview
Java 21 + Spring Boot 3.4.5 microservice implementing a complete Student CRUD API with layered architecture. Uses Gradle, H2 in-memory database for development, JPA with Hibernate, and strict 3-layer architecture (controller → service → repository).

## Architecture & Package Structure

**Layered Architecture - 3 tiers** (package-by-layer under `com.unibe.students`):
- **controller/** - HTTP endpoints, request validation, `@RestController` with `@RequestMapping("/api/v1/students")`
- **dto/** - Java Records for Request/Response (StudentRequestDTO, StudentResponseDTO, StudentPatchRequestDTO)  
- **service/** - Interface (StudentService) + Implementation (StudentServiceImpl) - ALL business logic here
- **repository/** - Spring Data JPA interfaces extending `JpaRepository<Student, UUID>`
- **entity/** - JPA entity with Lombok + UUID ID + createdAt/updatedAt audit fields
- **mapper/** - Manual mapper component (no MapStruct) handling entity↔DTO conversions
- **exception/** - Custom exceptions (ResourceNotFoundException, ConflictException, BadRequestException) + GlobalExceptionHandler
- **config/** - Configuration beans (JpaAuditingConfig for @EnableJpaAuditing)

**Key principle**: Controllers are thin (essentially just routing); ALL business logic must go in `StudentServiceImpl` marked with `@Service` and `@Transactional`.

## Data Model

**Student Entity** (JPA):
```
UUID id (auto-generated, PK)
String firstName (max 100, not null)
String lastName (max 100, not null)
String email (max 150, unique constraint uk_students_email, not null)
Integer age (not null)
String course (max 120, not null)
LocalDateTime createdAt (@CreatedDate, immutable)
LocalDateTime updatedAt (@LastModifiedDate, auto-updated)
```

**Lombok annotations on entity**: `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
**Audit handling**: `@EntityListeners(AuditingEntityListener.class)` + `@EnableJpaAuditing` on main class

## DTO Design

**Use Java Records** (immutable):
- **StudentRequestDTO** - Full 5 fields (firstName, lastName, email, age, course), all with `@NotBlank/@NotNull` + validation annotations
- **StudentResponseDTO** - Full 8 fields including id, createdAt, updatedAt (read-only)
- **StudentPatchRequestDTO** - All 5 fields as nullable, optional validation (allows partial updates)

All validation messages follow pattern: `"{field}: {message}"` (see StudentRequestDTO for examples)

## REST API Endpoints

**Pattern**: `/api/v1/students` with resource-oriented semantics

| Method | Endpoint | Behavior |
|--------|----------|----------|
| GET | `/api/v1/students` | List paginated (default size=20, sort by lastName), returns Page<StudentResponseDTO> |
| GET | `/api/v1/students/{id}` | Get by UUID, throws ResourceNotFoundException if missing |
| GET | `/api/v1/students/search?name=X` or `?email=Y` | Search by firstName/lastName/email (partial, case-insensitive) or exact email; mutually exclusive params, throws BadRequestException if both provided |
| POST | `/api/v1/students` | Create from StudentRequestDTO, returns 201 with Location header, throws ConflictException if email exists |
| PUT | `/api/v1/students/{id}` | Full update from StudentRequestDTO, throws ConflictException if new email conflicts |
| PATCH | `/api/v1/students/{id}` | Partial update from StudentPatchRequestDTO (null fields skipped); mapper's `applyPatch()` handles nulls |
| DELETE | `/api/v1/students/{id}` | Physical delete, returns 204 No Content |

**Common response wrapping**: All responses use Spring's `ResponseEntity` (e.g., `return ResponseEntity.ok(...)`). Created responses use `ResponseEntity.created(URI.create("/api/v1/students/" + createdStudent.id()))`

## Critical Patterns & Conventions

### Service Layer Implementation
- **Interface + Implementation pattern**: Service is an interface; implementation is `@Service` + `@Transactional`
- **Read-only transactions**: Methods use `@Transactional(readOnly = true)` explicitly
- **Helper methods**: Use private methods like `getStudentOrThrow(UUID id)` to avoid code duplication
- **Email uniqueness**: Checked via private `ensureEmailIsUnique(String email, UUID currentId)` that filters by ID (allows same ID, rejects different ID with same email)
- **Search parameter validation**: Throws `BadRequestException` if neither or both name/email provided to search endpoint

### Mapper Implementation  
- **Manual mapping** (no MapStruct): Component with methods:
  - `toEntity(StudentRequestDTO)` → Student via Builder
  - `toResponse(Student)` → StudentResponseDTO constructor
  - `updateEntity(StudentRequestDTO, Student)` → Mutate student in-place (for PUT)
  - `applyPatch(StudentPatchRequestDTO, Student)` → Null-safe field updates (for PATCH)

### Exception Handling
- **Global exception handler**: `@RestControllerAdvice` with `@ExceptionHandler` methods returning `ResponseEntity<ErrorResponse>`
- **Error response structure**: Record with fields: timestamp (Instant.now()), status (int HTTP code), error (http.HttpStatus.getReasonPhrase()), message, path, details (List<String>)
- **Custom exceptions** extend Exception (no checked/unchecked distinction enforced):
  - ResourceNotFoundException (404) 
  - ConflictException (409)
  - BadRequestException (400)
- **Validation errors**: MethodArgumentNotValidException extracts field errors; ConstraintViolationException extracts constraint violations

### Repository Queries
- **Custom @Query methods** use JPQL with named params (e.g., `@Param("term")`)
- **Search by term**: Case-insensitive using `lower(s.firstName) like lower(concat('%', :term, '%'))` (searches firstName, lastName, email)
- **Search by email**: Case-insensitive exact match
- **findByEmailIgnoreCase(String)** - Simple derived query for duplicate checking

### Database & Transactions
- **H2 in-memory**: development/test database (jdbc:h2:mem:)
- **Hibernate DDL**: `ddl-auto: update` in dev, `create-drop` in test
- **Transaction management**: Spring manages via `@Transactional` (default class-level)

## Build & Test Commands

**Gradle wrapper** (use `./gradlew` on Windows PowerShell):
```bash
./gradlew build              # Build and test
./gradlew test               # Run tests only
./gradlew bootRun            # Run application (port 8080 by default)
./gradlew clean              # Clean build artifacts
```

**Access running app**:
- Main API: `http://localhost:8080/api/v1/students`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:studentsdb`)

## Testing Approach

- **Integration tests** (no unit tests): `@SpringBootTest` + `@AutoConfigureMockMvc` 
- **Test database**: Separate h2 in-memory with clean schema per test (see application-test.properties)
- **MockMvc**: HTTP assertions using hamcrest matchers and jsonPath
- **Arrange-Act-Assert pattern**: Standard test structure
- **BeforeEach setup**: `studentRepository.deleteAll()` for test isolation
- **No container**: Tests use H2 in-memory (not Docker/testcontainers)

## Dependency Injection & Configuration

- **Constructor injection only** (enforced via Lombok's `@RequiredArgsConstructor`)
- Example: `StudentServiceImpl` injects `StudentRepository` + `StudentMapper`
- **No field injection** @Autowired usage

## Key Implementation Details When Adding Features

1. **Always update StudentService interface first**, then StudentServiceImpl
2. **Mapper methods**: Add before service uses them (toEntity, toResponse, updateEntity, applyPatch)
3. **Repository methods**: Add @Query or derived from JpaRepository before service uses them
4. **DTOs**: Create as Records with appropriate validation annotations
5. **Exception handling**: Add @ExceptionHandler in GlobalExceptionHandler if new custom exception created
6. **Transactions**: Mark read queries with `@Transactional(readOnly=true)`, writes use default `@Transactional`

## Important Files Reference

| File | Purpose |
|------|---------|
| `build.gradle` (students module) | Dependencies, Java 21 toolchain, Spring Boot 3.4.5 plugin |
| `application.yml` | Dev config (H2 URL, JPA settings, port 8080, console enabled) |
| `application-test.properties` | Test config (clean-drop DDL, WARN logging except com.unibe.students=INFO) |
| `StudentServiceImpl` | All business logic MUST be here (not in controller) |
| `GlobalExceptionHandler` | Centralized error handling and response formatting |
| `StudentControllerIntegrationTests` | 20+ tests covering all CRUD + edge cases (validation, conflicts, not found cases) |

## Development Workflow

1. **Start app**: `./gradlew bootRun` (listens on 8080)
2. **Run tests**: `./gradlew test` (uses test profile, H2 create-drop)
3. **Manual testing**: Use Postman collection in `students/postman_collection.json` or curl
4. **Check H2**: Navigate to `http://localhost:8080/h2-console` while running to inspect data

## Code Quality & Standards

- **Clean Code**: DRY (no code duplication), meaningful names, short methods
- **SOLID principles**: Single Responsibility (one handler per exception type), Dependency Injection
- **All documentation in English**: Classes, methods, variables, comments
- **Lombok**: Reduces boilerplate (getters/setters/builders/constructors auto-generated)

## Extending the Project

**To add a new entity (e.g., Course)**:
1. Create Course entity with UUID id, audit fields, @Entity
2. Create CourseRequestDTO + CourseResponseDTO as Records
3. Create CourseRepository extending JpaRepository
4. Create CourseService interface + CourseServiceImpl with @Service, @Transactional
5. Create CourseMapper with toEntity, toResponse, updateEntity, applyPatch
6. Create CourseController with @RestController, @RequestMapping("/api/v1/courses")
7. Add custom exceptions if needed
8. Add @ExceptionHandler methods to GlobalExceptionHandler
9. Write integration tests using same pattern as StudentControllerIntegrationTests

**Use this exact structure** to maintain consistency across microservices.

