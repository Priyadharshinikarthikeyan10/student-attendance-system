package com.attendance.controller;

import com.attendance.model.AttendanceRecord;
import com.attendance.service.AttendanceService;
import com.attendance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Main Web Controller
 * Handles web page requests
 */
@Controller
public class WebController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private AttendanceService attendanceService;
    
    /**
     * Home page - Dashboard
     */
    @GetMapping("/")
    public String home(Model model) {
        return dashboard(model);
    }
    
    /**
     * Dashboard page
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Get dashboard statistics
        long totalStudents = studentService.getTotalStudentCount();
        long totalAttendanceRecords = attendanceService.getTotalAttendanceCount();
        
        // Get today's attendance statistics
        LocalDate today = LocalDate.now();
        Map<String, Long> todayStats = attendanceService.getAttendanceStatistics(today);
        
        // Get recent attendance records
        List<AttendanceRecord> recentRecords = attendanceService.getRecentAttendanceRecords();
        
        // Get student count by class
        List<Object[]> classCounts = studentService.getStudentCountByClass();
        
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalAttendanceRecords", totalAttendanceRecords);
        model.addAttribute("todayStats", todayStats);
        model.addAttribute("recentRecords", recentRecords);
        model.addAttribute("classCounts", classCounts);
        model.addAttribute("currentDate", today);
        
        return "dashboard";
    }
    
    /**
     * Students management page
     */
    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("totalStudents", studentService.getTotalStudentCount());
        return "students";
    }
    
    /**
     * Add student page
     */
    @GetMapping("/students/add")
    public String addStudentForm(Model model) {
        model.addAttribute("student", new com.attendance.model.Student());
        return "add-student";
    }
    
    /**
     * Mark attendance page
     */
    @GetMapping("/attendance")
    public String attendance(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("currentDate", today);
        model.addAttribute("todayAttendance", attendanceService.getAttendanceByDate(today));
        return "attendance";
    }
    
    /**
     * User profile page
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("currentDate", today);
        return "profile";
    }
}