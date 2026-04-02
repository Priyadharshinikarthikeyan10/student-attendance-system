package com.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application Class
 * Student Attendance Management System
 */
@SpringBootApplication
public class StudentAttendanceWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentAttendanceWebApplication.class, args);
        System.out.println("\n==============================================");
        System.out.println("🎓 Student Attendance Management System");
        System.out.println("📱 Web Application Started Successfully!");
        System.out.println("🌐 Open your browser and go to:");
        System.out.println("   http://localhost:8080");
        System.out.println("==============================================\n");
    }
}