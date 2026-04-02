@echo off
echo ========================================
echo   Student Attendance Management System
echo ========================================
echo.

echo Setting up Java and Maven environment...
set PATH=%PATH%;C:\Program Files\Microsoft\jdk-17.0.16.8-hotspot\bin;C:\apache-maven-3.9.5\bin

echo.
echo Checking Java version...
java -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java not found! Please ensure Java 17+ is installed.
    pause
    exit /b 1
)

echo.
echo Checking Maven version...
mvn --version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven not found! Please ensure Maven is installed.
    pause
    exit /b 1
)

echo.
echo ========================================
echo   Starting Spring Boot Application...
echo ========================================
echo   Application will be available at:
echo   http://localhost:8080
echo.
echo   Login Credentials:
echo   - Admin:   admin / admin123
echo   - Teacher: teacher / teacher123  
echo   - User:    user / user123
echo.
echo   Press Ctrl+C to stop the application
echo ========================================
echo.

mvn spring-boot:run

echo.
echo Application stopped.
pause