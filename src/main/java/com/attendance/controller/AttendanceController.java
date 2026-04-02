package com.attendance.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import com.attendance.service.AttendanceService;
import com.attendance.service.StudentService;

/**
 * Attendance Controller
 * Handles attendance-related operations
 */
@Controller
@RequestMapping("/attendance")
public class AttendanceController {
    
    @Autowired
    private AttendanceService attendanceService;
    
    @Autowired
    private StudentService studentService;
    
    /**
     * Mark attendance for multiple students (main form submission)
     */
    @PostMapping({"/mark", "/save"})
    public String markAttendance(@RequestParam("attendanceDate") LocalDate date,
                               @RequestParam Map<String, String> allParams,
                               RedirectAttributes redirectAttributes) {
        try {
            // Extract indexed parameters from the map
            Map<Integer, Long> studentIds = new HashMap<>();
            Map<Integer, String> statuses = new HashMap<>();
            Map<Integer, String> remarks = new HashMap<>();
            
            // Parse all parameters with index pattern
            for (Map.Entry<String, String> entry : allParams.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                
                if (key.startsWith("studentId_")) {
                    int index = Integer.parseInt(key.substring("studentId_".length()));
                    studentIds.put(index, Long.parseLong(value));
                } else if (key.startsWith("status_")) {
                    int index = Integer.parseInt(key.substring("status_".length()));
                    statuses.put(index, value);
                } else if (key.startsWith("remarks_")) {
                    int index = Integer.parseInt(key.substring("remarks_".length()));
                    remarks.put(index, value);
                }
            }
            
            if (studentIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "No students found. Please select a class with students.");
                return "redirect:/attendance";
            }
            
            int markedCount = 0;
            // Process each student
            for (Integer index : studentIds.keySet()) {
                Long studentId = studentIds.get(index);
                String statusStr = statuses.get(index);
                
                // Skip if no status selected for this student
                if (statusStr == null || statusStr.trim().isEmpty()) {
                    continue;
                }
                
                String remark = remarks.getOrDefault(index, "");
                
                Optional<Student> student = studentService.getStudentById(studentId);
                if (student.isPresent()) {
                    AttendanceRecord.AttendanceStatus status = AttendanceRecord.AttendanceStatus.valueOf(statusStr);
                    attendanceService.markAttendance(student.get(), date, status, remark);
                    markedCount++;
                }
            }
            
            if (markedCount > 0) {
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Attendance marked successfully for " + markedCount + " student(s)!");
            } else {
                redirectAttributes.addFlashAttribute("warningMessage", 
                    "No attendance records were saved. Please select status for at least one student.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error marking attendance: " + e.getMessage());
            e.printStackTrace(); // For debugging
        }
        return "redirect:/attendance";
    }
    
    /**
     * Mark attendance for single student
     */
    @PostMapping("/mark-single")
    public String markSingleAttendance(@RequestParam Long studentId,
                                     @RequestParam LocalDate date,
                                     @RequestParam String status,
                                     @RequestParam(required = false) String remarks,
                                     RedirectAttributes redirectAttributes) {
        try {
            Optional<Student> student = studentService.getStudentById(studentId);
            if (student.isPresent()) {
                AttendanceRecord.AttendanceStatus attendanceStatus = AttendanceRecord.AttendanceStatus.valueOf(status);
                attendanceService.markAttendance(student.get(), date, attendanceStatus, remarks);
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Attendance marked for " + student.get().getName() + "!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error marking attendance: " + e.getMessage());
        }
        return "redirect:/attendance";
    }
    
    /**
     * View attendance by date
     */
    @GetMapping("/date/{date}")
    public String viewAttendanceByDate(@PathVariable LocalDate date, Model model) {
        model.addAttribute("attendanceRecords", attendanceService.getAttendanceByDate(date));
        model.addAttribute("selectedDate", date);
        model.addAttribute("attendanceStats", attendanceService.getAttendanceStatistics(date));
        return "attendance-by-date";
    }
    
    /**
     * View attendance by class and date
     */
    @GetMapping("/class/{className}/date/{date}")
    public String viewAttendanceByClassAndDate(@PathVariable String className, 
                                             @PathVariable LocalDate date, Model model) {
        model.addAttribute("attendanceRecords", attendanceService.getAttendanceByClassAndDate(className, date));
        model.addAttribute("selectedClass", className);
        model.addAttribute("selectedDate", date);
        return "attendance-by-class";
    }
    
    /**
     * Student attendance history
     */
    @GetMapping("/student/{studentId}")
    public String studentAttendanceHistory(@PathVariable Long studentId, Model model) {
        Optional<Student> student = studentService.getStudentById(studentId);
        if (student.isPresent()) {
            model.addAttribute("student", student.get());
            model.addAttribute("attendanceRecords", attendanceService.getAttendanceByStudent(student.get()));
            
            // Calculate attendance percentage for last 30 days
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(30);
            Double percentage = attendanceService.getAttendancePercentage(student.get(), startDate, endDate);
            model.addAttribute("attendancePercentage", percentage);
            
            return "student-attendance";
        }
        return "redirect:/students";
    }
}