package com.unibe.students.repository;

import com.unibe.students.entity.Student;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            select s from Student s
            where lower(s.firstName) like lower(concat('%', :term, '%'))
               or lower(s.lastName) like lower(concat('%', :term, '%'))
               or lower(s.email) like lower(concat('%', :term, '%'))
            """)
    Page<Student> searchByTerm(@Param("term") String term, Pageable pageable);

    @Query("""
            select s from Student s
            where lower(s.email) = lower(:email)
            """)
    Page<Student> searchByEmail(@Param("email") String email, Pageable pageable);
}
