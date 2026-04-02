package com.attendance.service;

import com.attendance.model.Student;
import com.attendance.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Student Service Class
 * Business logic for student operations
 */
@Service
@Transactional
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    /**
     * Save a new student
     */
    public Student saveStudent(Student student) {
        if (studentRepository.existsByRollNumber(student.getRollNumber())) {
            throw new RuntimeException("Student with roll number " + student.getRollNumber() + " already exists!");
        }
        return studentRepository.save(student);
    }
    
    /**
     * Update an existing student
     */
    public Student updateStudent(Student student) {
        // Check if roll number is taken by another student
        Optional<Student> existingStudent = studentRepository.findByRollNumber(student.getRollNumber());
        if (existingStudent.isPresent() && !existingStudent.get().getId().equals(student.getId())) {
            throw new RuntimeException("Student with roll number " + student.getRollNumber() + " already exists!");
        }
        return studentRepository.save(student);
    }
    
    /**
     * Get all students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAllOrderByClassAndRoll();
    }
    
    /**
     * Get student by ID
     */
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }
    
    /**
     * Get student by roll number
     */
    public Optional<Student> getStudentByRollNumber(String rollNumber) {
        return studentRepository.findByRollNumber(rollNumber);
    }
    
    /**
     * Get students by class
     */
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }
    
    /**
     * Search students by name or roll number
     */
    public List<Student> searchStudents(String searchTerm) {
        return studentRepository.searchByNameOrRollNumber(searchTerm);
    }
    
    /**
     * Delete student by ID
     */
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
    
    /**
     * Get total student count
     */
    public long getTotalStudentCount() {
        return studentRepository.count();
    }
    
    /**
     * Get student count by class
     */
    public List<Object[]> getStudentCountByClass() {
        return studentRepository.countStudentsByClass();
    }
    
    /**
     * Check if roll number exists
     */
    public boolean isRollNumberExists(String rollNumber) {
        return studentRepository.existsByRollNumber(rollNumber);
    }
    
    /**
     * Get all unique class names
     */
    public List<String> getAllClasses() {
        return studentRepository.countStudentsByClass().stream()
                .map(obj -> (String) obj[0])
                .distinct()
                .sorted()
                .toList();
    }
}