# Student Attendance Management System

This is a comprehensive Java Spring Boot web application for managing student attendance with a modern, responsive web interface.

## Project Overview

- **Technology Stack**: Spring Boot 3.1.5, Thymeleaf, Bootstrap 5.3.0, H2 Database, JPA/Hibernate
- **Build Tool**: Maven
- **Java Version**: 17+
- **Database**: H2 (in-memory for development)

## Features

✅ **Student Management**
- Add, edit, and delete students
- Student profile management with personal details
- Class-wise student organization

✅ **Attendance Tracking**
- Daily attendance marking with Present/Absent/Late status
- Bulk attendance operations (Mark All Present)
- Date and class-based filtering

✅ **Reporting & Analytics**
- Comprehensive attendance reports
- Class-wise and student-wise statistics
- Visual charts and analytics dashboard
- Export functionality

✅ **Modern Web Interface**
- Responsive Bootstrap 5 design
- Interactive dashboard with statistics
- Mobile-friendly interface
- Professional styling with Font Awesome icons

## Project Structure

```
src/
├── main/
│   ├── java/com/attendance/
│   │   ├── StudentAttendanceWebApplication.java    # Main application class
│   │   ├── model/
│   │   │   ├── Student.java                        # Student entity
│   │   │   └── AttendanceRecord.java               # Attendance entity
│   │   ├── repository/
│   │   │   ├── StudentRepository.java              # Student data access
│   │   │   └── AttendanceRecordRepository.java     # Attendance data access
│   │   ├── service/
│   │   │   ├── StudentService.java                 # Student business logic
│   │   │   └── AttendanceService.java              # Attendance business logic
│   │   └── controller/
│   │       ├── WebController.java                  # Main web controller
│   │       ├── StudentController.java              # Student management
│   │       └── AttendanceController.java           # Attendance management
│   └── resources/
│       ├── templates/                              # Thymeleaf HTML templates
│       │   ├── dashboard.html                      # Main dashboard
│       │   ├── students.html                       # Student list
│       │   ├── add-student.html                    # Add student form
│       │   ├── edit-student.html                   # Edit student form
│       │   ├── attendance.html                     # Attendance marking
│       │   └── reports.html                        # Reports & analytics
│       ├── static/
│       │   ├── css/style.css                       # Custom styles
│       │   └── js/main.js                          # Custom JavaScript
│       └── application.properties                  # Configuration
└── pom.xml                                         # Maven dependencies
```

## How to Run

1. **Prerequisites**: Java 17+ and Maven installed
2. **Clone/Download** the project
3. **Navigate** to project directory
4. **Compile**: `mvn clean compile`
5. **Run**: `mvn spring-boot:run`
6. **Access**: Open browser to `http://localhost:8080`

## Database Access

- **H2 Console**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:attendance_db`
- **Username**: `sa`
- **Password**: (empty)

## Key Components

### Entities
- **Student**: Stores student information (name, roll number, class, contact details)
- **AttendanceRecord**: Tracks attendance with status, date, and remarks

### Controllers
- **WebController**: Handles main dashboard and navigation
- **StudentController**: Manages student CRUD operations
- **AttendanceController**: Handles attendance marking and viewing

### Services
- **StudentService**: Business logic for student management
- **AttendanceService**: Business logic for attendance operations

### Features Implemented
- Complete MVC architecture
- JPA entity relationships
- Form validation
- Responsive web design
- Real-time statistics
- Search and filtering
- Export capabilities

## Development Status

✅ Project scaffolding complete
✅ Entity models implemented
✅ Repository layer complete
✅ Service layer implemented
✅ Web controllers functional
✅ HTML templates created
✅ Static resources (CSS/JS) ready
✅ Application compiled successfully
✅ Application running on http://localhost:8080
✅ Database tables created automatically
✅ Web interface accessible and functional

## Next Steps

The application is fully functional and ready for use. You can:
1. Add students through the web interface
2. Mark daily attendance
3. View reports and analytics
4. Export attendance data
5. Customize styling and add additional features as needed