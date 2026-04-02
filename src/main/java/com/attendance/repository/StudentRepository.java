package com.attendance.repository;

import com.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Student Repository Interface
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // Find student by roll number
    Optional<Student> findByRollNumber(String rollNumber);
    
    // Find students by class name
    List<Student> findByClassName(String className);
    
    // Find students by name containing (case-insensitive search)
    List<Student> findByNameContainingIgnoreCase(String name);
    
    // Check if roll number exists
    boolean existsByRollNumber(String rollNumber);
    
    // Find all students ordered by class and roll number
    @Query("SELECT s FROM Student s ORDER BY s.className, s.rollNumber")
    List<Student> findAllOrderByClassAndRoll();
    
    // Count students by class
    @Query("SELECT s.className, COUNT(s) FROM Student s GROUP BY s.className")
    List<Object[]> countStudentsByClass();
    
    // Search students by name or roll number
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Student> searchByNameOrRollNumber(@Param("searchTerm") String searchTerm);
}