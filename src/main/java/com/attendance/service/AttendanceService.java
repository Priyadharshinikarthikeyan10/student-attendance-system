package com.attendance.service;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import com.attendance.repository.AttendanceRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Attendance Service Class
 * Business logic for attendance operations
 */
@Service
@Transactional
public class AttendanceService {
    
    @Autowired
    private AttendanceRecordRepository attendanceRepository;
    
    /**
     * Mark attendance for a student
     */
    public AttendanceRecord markAttendance(Student student, LocalDate date, AttendanceRecord.AttendanceStatus status, String remarks) {
        // Check if attendance already exists for this student on this date
        Optional<AttendanceRecord> existingRecord = attendanceRepository.findByStudentAndAttendanceDate(student, date);
        
        if (existingRecord.isPresent()) {
            // Update existing record
            AttendanceRecord record = existingRecord.get();
            record.setStatus(status);
            record.setRemarks(remarks);
            return attendanceRepository.save(record);
        } else {
            // Create new record
            AttendanceRecord newRecord = new AttendanceRecord(student, date, status);
            newRecord.setRemarks(remarks);
            return attendanceRepository.save(newRecord);
        }
    }
    
    /**
     * Get attendance records for a specific date
     */
    public List<AttendanceRecord> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }
    
    /**
     * Get attendance records for a student
     */
    public List<AttendanceRecord> getAttendanceByStudent(Student student) {
        return attendanceRepository.findByStudentOrderByAttendanceDateDesc(student);
    }
    
    /**
     * Get attendance records by date range
     */
    public List<AttendanceRecord> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
    }
    
    /**
     * Get attendance by class and date
     */
    public List<AttendanceRecord> getAttendanceByClassAndDate(String className, LocalDate date) {
        return attendanceRepository.findByClassAndDate(className, date);
    }
    
    /**
     * Get attendance statistics for a date
     */
    public Map<String, Long> getAttendanceStatistics(LocalDate date) {
        List<Object[]> stats = attendanceRepository.countByStatusAndDate(date);
        Map<String, Long> result = new HashMap<>();
        
        // Initialize all statuses with 0
        for (AttendanceRecord.AttendanceStatus status : AttendanceRecord.AttendanceStatus.values()) {
            result.put(status.name(), 0L);
        }
        
        // Update with actual counts
        for (Object[] stat : stats) {
            result.put(stat[0].toString(), (Long) stat[1]);
        }
        
        return result;
    }
    
    /**
     * Get attendance percentage for a student
     */
    public Double getAttendancePercentage(Student student, LocalDate startDate, LocalDate endDate) {
        Double percentage = attendanceRepository.getAttendancePercentage(student, startDate, endDate);
        return percentage != null ? percentage : 0.0;
    }
    
    /**
     * Get recent attendance records
     */
    public List<AttendanceRecord> getRecentAttendanceRecords() {
        return attendanceRepository.findTop10ByOrderByMarkedAtDesc();
    }
    
    /**
     * Check if attendance exists for student on date
     */
    public boolean isAttendanceMarked(Student student, LocalDate date) {
        return attendanceRepository.existsByStudentAndAttendanceDate(student, date);
    }
    
    /**
     * Get attendance record by ID
     */
    public Optional<AttendanceRecord> getAttendanceById(Long id) {
        return attendanceRepository.findById(id);
    }
    
    /**
     * Delete attendance record
     */
    public void deleteAttendance(Long id) {
        attendanceRepository.deleteById(id);
    }
    
    /**
     * Get total attendance records count
     */
    public long getTotalAttendanceCount() {
        return attendanceRepository.count();
    }

    /**
     * Generate comprehensive report data
     */
    public Map<String, Object> generateReportData(String className, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> reportData = new HashMap<>();
        
        // Get attendance records for date range
        List<AttendanceRecord> records;
        if (className != null && !className.isEmpty()) {
            records = attendanceRepository.findByClassAndDateRange(className, startDate, endDate);
        } else {
            records = attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
        }
        
        // Calculate statistics
        long totalRecords = records.size();
        long presentCount = records.stream().filter(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.PRESENT).count();
        long absentCount = records.stream().filter(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.ABSENT).count();
        long lateCount = records.stream().filter(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.LATE).count();
        
        double attendancePercentage = totalRecords > 0 ? (presentCount + lateCount) * 100.0 / totalRecords : 0.0;
        
        reportData.put("totalRecords", totalRecords);
        reportData.put("presentCount", presentCount);
        reportData.put("absentCount", absentCount);
        reportData.put("lateCount", lateCount);
        reportData.put("attendancePercentage", String.format("%.2f", attendancePercentage));
        reportData.put("records", records);
        
        // Class-wise summary
        Map<String, Map<String, Long>> classSummary = new HashMap<>();
        records.stream().forEach(record -> {
            String studentClass = record.getStudent().getClassName();
            classSummary.putIfAbsent(studentClass, new HashMap<>());
            Map<String, Long> classStats = classSummary.get(studentClass);
            
            String status = record.getStatus().name();
            classStats.put(status, classStats.getOrDefault(status, 0L) + 1);
            classStats.put("TOTAL", classStats.getOrDefault("TOTAL", 0L) + 1);
        });
        reportData.put("classSummary", classSummary);
        
        // Student-wise summary
        Map<Long, Map<String, Object>> studentSummary = new HashMap<>();
        records.stream().forEach(record -> {
            Long studentId = record.getStudent().getId();
            studentSummary.putIfAbsent(studentId, new HashMap<>());
            Map<String, Object> studentStats = studentSummary.get(studentId);
            
            if (!studentStats.containsKey("student")) {
                studentStats.put("student", record.getStudent());
                studentStats.put("PRESENT", 0L);
                studentStats.put("ABSENT", 0L);
                studentStats.put("LATE", 0L);
                studentStats.put("TOTAL", 0L);
            }
            
            String status = record.getStatus().name();
            studentStats.put(status, (Long) studentStats.get(status) + 1);
            studentStats.put("TOTAL", (Long) studentStats.get("TOTAL") + 1);
            
            // Calculate percentage
            long total = (Long) studentStats.get("TOTAL");
            long present = (Long) studentStats.get("PRESENT");
            long late = (Long) studentStats.get("LATE");
            double percentage = total > 0 ? (present + late) * 100.0 / total : 0.0;
            studentStats.put("PERCENTAGE", percentage);
        });
        reportData.put("studentSummary", studentSummary);
        
        return reportData;
    }

    /**
     * Export report as CSV
     */
    public String exportReportAsCSV(String className, LocalDate startDate, LocalDate endDate, String reportType) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Attendance Report\n");
        csv.append("Generated: ").append(LocalDate.now()).append("\n");
        csv.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n");
        if (className != null && !className.isEmpty()) {
            csv.append("Class: ").append(className).append("\n");
        }
        csv.append("\n");
        
        Map<String, Object> reportData = generateReportData(className, startDate, endDate);
        
        if ("detailed".equals(reportType)) {
            // Detailed report
            csv.append("Roll Number,Student Name,Class,Date,Status,Remarks\n");
            @SuppressWarnings("unchecked")
            List<AttendanceRecord> records = (List<AttendanceRecord>) reportData.get("records");
            for (AttendanceRecord record : records) {
                csv.append(record.getStudent().getRollNumber()).append(",");
                csv.append("\"").append(record.getStudent().getName()).append("\",");
                csv.append(record.getStudent().getClassName()).append(",");
                csv.append(record.getAttendanceDate()).append(",");
                csv.append(record.getStatus()).append(",");
                csv.append("\"").append(record.getRemarks() != null ? record.getRemarks() : "").append("\"\n");
            }
        } else {
            // Summary report - Student-wise
            csv.append("Roll Number,Student Name,Class,Total Days,Present,Absent,Late,Attendance %\n");
            @SuppressWarnings("unchecked")
            Map<Long, Map<String, Object>> studentSummary = (Map<Long, Map<String, Object>>) reportData.get("studentSummary");
            
            studentSummary.values().forEach(stats -> {
                Student student = (Student) stats.get("student");
                csv.append(student.getRollNumber()).append(",");
                csv.append("\"").append(student.getName()).append("\",");
                csv.append(student.getClassName()).append(",");
                csv.append(stats.get("TOTAL")).append(",");
                csv.append(stats.get("PRESENT")).append(",");
                csv.append(stats.get("ABSENT")).append(",");
                csv.append(stats.get("LATE")).append(",");
                csv.append(String.format("%.2f", stats.get("PERCENTAGE"))).append("\n");
            });
        }
        
        return csv.toString();
    }

    /**
     * Get chart data for reports
     */
    public Map<String, Object> getChartData(String className, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> chartData = new HashMap<>();
        Map<String, Object> reportData = generateReportData(className, startDate, endDate);
        
        // Attendance distribution (pie chart)
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("Present", (Long) reportData.get("presentCount"));
        distribution.put("Absent", (Long) reportData.get("absentCount"));
        distribution.put("Late", (Long) reportData.get("lateCount"));
        chartData.put("distribution", distribution);
        
        // Daily trend (line chart)
        @SuppressWarnings("unchecked")
        List<AttendanceRecord> records = (List<AttendanceRecord>) reportData.get("records");
        Map<LocalDate, Map<String, Long>> dailyStats = new HashMap<>();
        
        records.forEach(record -> {
            LocalDate date = record.getAttendanceDate();
            dailyStats.putIfAbsent(date, new HashMap<>());
            Map<String, Long> dayStats = dailyStats.get(date);
            
            String status = record.getStatus().name();
            dayStats.put(status, dayStats.getOrDefault(status, 0L) + 1);
            dayStats.put("TOTAL", dayStats.getOrDefault("TOTAL", 0L) + 1);
        });
        
        Map<String, Double> dailyPercentages = new HashMap<>();
        dailyStats.forEach((date, stats) -> {
            long total = stats.get("TOTAL");
            long present = stats.getOrDefault("PRESENT", 0L);
            long late = stats.getOrDefault("LATE", 0L);
            double percentage = total > 0 ? (present + late) * 100.0 / total : 0.0;
            dailyPercentages.put(date.toString(), percentage);
        });
        chartData.put("dailyTrend", dailyPercentages);
        
        return chartData;
    }
}