package com.attendance.repository;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Attendance Record Repository Interface
 */
@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    
    // Find attendance by student and date
    Optional<AttendanceRecord> findByStudentAndAttendanceDate(Student student, LocalDate date);
    
    // Find all attendance records for a specific date
    List<AttendanceRecord> findByAttendanceDate(LocalDate date);
    
    // Find attendance records by date range
    List<AttendanceRecord> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Find attendance records by student
    List<AttendanceRecord> findByStudentOrderByAttendanceDateDesc(Student student);
    
    // Find attendance records by student and date range
    List<AttendanceRecord> findByStudentAndAttendanceDateBetween(Student student, LocalDate startDate, LocalDate endDate);
    
    // Find attendance by class and date
    @Query("SELECT ar FROM AttendanceRecord ar JOIN ar.student s WHERE s.className = :className AND ar.attendanceDate = :date")
    List<AttendanceRecord> findByClassAndDate(@Param("className") String className, @Param("date") LocalDate date);
    
    // Count attendance by status for a date
    @Query("SELECT ar.status, COUNT(ar) FROM AttendanceRecord ar WHERE ar.attendanceDate = :date GROUP BY ar.status")
    List<Object[]> countByStatusAndDate(@Param("date") LocalDate date);
    
    // Get attendance percentage for a student
    @Query("SELECT " +
           "(COUNT(CASE WHEN ar.status = 'PRESENT' OR ar.status = 'LATE' THEN 1 END) * 100.0 / COUNT(ar)) " +
           "FROM AttendanceRecord ar WHERE ar.student = :student AND ar.attendanceDate BETWEEN :startDate AND :endDate")
    Double getAttendancePercentage(@Param("student") Student student, 
                                 @Param("startDate") LocalDate startDate, 
                                 @Param("endDate") LocalDate endDate);
    
    // Get recent attendance records
    List<AttendanceRecord> findTop10ByOrderByMarkedAtDesc();
    
    // Check if attendance exists for student on date
    boolean existsByStudentAndAttendanceDate(Student student, LocalDate date);
    
    // Find attendance by class and date range
    @Query("SELECT ar FROM AttendanceRecord ar JOIN ar.student s WHERE s.className = :className AND ar.attendanceDate BETWEEN :startDate AND :endDate ORDER BY ar.attendanceDate DESC")
    List<AttendanceRecord> findByClassAndDateRange(@Param("className") String className, 
                                                   @Param("startDate") LocalDate startDate, 
                                                   @Param("endDate") LocalDate endDate);
}