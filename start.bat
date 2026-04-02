@echo off
echo ================================================
echo   Student Attendance Management System
echo   Quick Start (Skip Build)
echo ================================================
echo.

echo Starting Spring Boot Application...
echo.
echo Access the application at: http://localhost:8080
echo.
echo Login Credentials:
echo   Admin    : admin / admin123
echo   Teacher  : teacher / teacher123
echo   User     : user / user123
echo.
echo Press Ctrl+C to stop the server
echo.

call mvn spring-boot:run
