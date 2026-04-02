@echo off
echo ================================================
echo   Student Attendance Management System
echo   Starting Application...
echo ================================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven and try again
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher and try again
    pause
    exit /b 1
)

echo [1/2] Building the project...
echo.
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed. Please check the errors above.
    pause
    exit /b 1
)

echo.
echo ================================================
echo   Build Successful!
echo ================================================
echo.
echo [2/2] Starting Spring Boot Application...
echo.
echo Access the application at: http://localhost:8080
echo.
echo Login Credentials:
echo   Admin    : admin / admin123
echo   Teacher  : teacher / teacher123
echo   User     : user / user123
echo.
echo H2 Console: http://localhost:8080/h2-console
echo   JDBC URL : jdbc:h2:mem:attendance_db
echo   Username : sa
echo   Password : (leave blank)
echo.
echo ================================================
echo   Press Ctrl+C to stop the server
echo ================================================
echo.

REM Run the application
call mvn spring-boot:run
