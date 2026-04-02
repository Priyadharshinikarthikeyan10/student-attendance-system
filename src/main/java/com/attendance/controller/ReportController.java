package com.attendance.controller;

import com.attendance.service.AttendanceService;
import com.attendance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Report Controller
 * Handles attendance report generation and export
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private StudentService studentService;

    /**
     * Main reports page with filters
     */
    @GetMapping
    public String reports(
            @RequestParam(required = false) String selectedClass,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "summary") String reportType,
            Model model) {

        // Set default dates if not provided
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(7);
        }

        // Get attendance statistics
        Map<String, Object> reportData = attendanceService.generateReportData(selectedClass, startDate, endDate);
        
        // Add data to model
        model.addAttribute("currentDate", LocalDate.now());
        model.addAttribute("selectedClass", selectedClass);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("reportType", reportType);
        model.addAttribute("reportData", reportData);
        model.addAttribute("weeklyRecords", attendanceService.getAttendanceByDateRange(startDate, endDate));
        model.addAttribute("todayStats", attendanceService.getAttendanceStatistics(LocalDate.now()));
        model.addAttribute("allClasses", studentService.getAllClasses());

        return "reports";
    }

    /**
     * Export report as CSV
     */
    @GetMapping("/export")
    public ResponseEntity<String> exportReport(
            @RequestParam(required = false) String selectedClass,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "summary") String reportType) {

        // Set default dates if not provided
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(7);
        }

        // Generate CSV content
        String csvContent = attendanceService.exportReportAsCSV(selectedClass, startDate, endDate, reportType);

        // Set up response headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "attendance_report_" + LocalDate.now() + ".csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvContent);
    }

    /**
     * Get chart data for reports (AJAX endpoint)
     */
    @GetMapping("/chart-data")
    public ResponseEntity<Map<String, Object>> getChartData(
            @RequestParam(required = false) String selectedClass,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(7);
        }

        Map<String, Object> chartData = attendanceService.getChartData(selectedClass, startDate, endDate);
        return ResponseEntity.ok(chartData);
    }
}
