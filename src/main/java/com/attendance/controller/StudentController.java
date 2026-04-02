package com.attendance.controller;

import com.attendance.model.Student;
import com.attendance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Student Controller
 * Handles student-related operations
 */
@Controller
@RequestMapping("/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * Save new student
     */
    @PostMapping("/save")
    public String saveStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Student " + student.getName() + " added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error adding student: " + e.getMessage());
        }
        return "redirect:/students";
    }
    
    /**
     * Edit student form
     */
    @GetMapping("/edit/{id}")
    public String editStudentForm(@PathVariable Long id, Model model) {
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isPresent()) {
            model.addAttribute("student", student.get());
            return "edit-student";
        }
        return "redirect:/students";
    }
    
    /**
     * Update student
     */
    @PostMapping("/update")
    public String updateStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            studentService.updateStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Student " + student.getName() + " updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error updating student: " + e.getMessage());
        }
        return "redirect:/students";
    }
    
    /**
     * Delete student
     */
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> student = studentService.getStudentById(id);
            if (student.isPresent()) {
                studentService.deleteStudent(id);
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Student " + student.get().getName() + " deleted successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error deleting student: " + e.getMessage());
        }
        return "redirect:/students";
    }
    
    /**
     * Search students
     */
    @GetMapping("/search")
    public String searchStudents(@RequestParam String query, Model model) {
        model.addAttribute("students", studentService.searchStudents(query));
        model.addAttribute("searchQuery", query);
        model.addAttribute("totalStudents", studentService.getTotalStudentCount());
        return "students";
    }
    
    /**
     * Students by class
     */
    @GetMapping("/class/{className}")
    public String studentsByClass(@PathVariable String className, Model model) {
        model.addAttribute("students", studentService.getStudentsByClass(className));
        model.addAttribute("selectedClass", className);
        model.addAttribute("totalStudents", studentService.getTotalStudentCount());
        return "students";
    }
}