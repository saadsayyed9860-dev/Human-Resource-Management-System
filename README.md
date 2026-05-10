Human Resource Management System (HRMS)

A secure and scalable backend Human Resource Management System (HRMS) built using Java and Spring Boot to automate core HR operations such as employee management, leave workflows, payroll management, and role-based access control.

The application follows clean layered architecture principles and provides secure RESTful APIs with JWT-based authentication, structured exception handling, and comprehensive API documentation using Swagger.

Features
JWT-based Authentication & Authorization
Role-Based Access Control (RBAC)
Employee Management Module
Leave Management Workflow
Payroll Management APIs
CSV Report Generation
API Documentation using Swagger
Request Validation & Exception Handling
Secure RESTful APIs
MySQL Database Integration
Layered Architecture (Controller → Service → Repository)
Tech Stack
Technology	Purpose
Java 17	Core Programming Language
Spring Boot	Backend Framework
Spring Security	Authentication & Authorization
JWT	Secure Token-Based Authentication
Hibernate (JPA)	ORM & Database Operations
MySQL	Relational Database
Maven	Dependency Management
Swagger/OpenAPI	API Documentation
Postman	API Testing
Architecture

The project follows a clean layered backend architecture:

Controller Layer → Handles API Requests
Service Layer → Business Logic Processing
Repository Layer → Database Operations
Database Layer → MySQL Database

This structure improves:

maintainability
modularity
scalability
separation of concerns
Core Modules
Authentication Module
User Login
JWT Token Generation
Role-Based Access Control
Employee Management
Add Employee
Update Employee
Employee Records Management
Leave Management
Apply Leave
Leave Approval Workflow
Conflict Detection & Validation
Payroll Management
Salary Record Management
Payroll Data APIs
CSV Report Generation
API Documentation

Swagger UI is integrated for API testing and documentation.

Example endpoints:

/auth/login
/employees
/leave/apply
/payroll/generate

Testing & Validation
API testing performed using Postman
Positive, negative, and edge-case scenarios validated
Request/response verification implemented for reliability
Input validation added for secure request handling
Security Features
JWT-based authentication
Password encryption
Protected API endpoints
Role-based authorization using Spring Security
Future Enhancements
Docker Support
CI/CD Integration
Email Notifications
Pagination & Filtering
Audit Logging
Microservices Migration
How to Run the Project
Clone Repository
git clone <your-github-link>
Configure Database

Update application.properties with MySQL credentials.

Run the Application
mvn spring-boot:run
Access Swagger UI
http://localhost:8080/swagger-ui/index.html
Project Highlights
Developed enterprise-style backend APIs using Spring Boot
Implemented secure authentication and authorization workflows
Designed scalable layered backend architecture
Applied object-oriented programming and database design principles
Performed API testing and debugging for reliability and stability
Author
Saad Sayyed

MCA Student | Java Backend Developer
Pune, Maharashtra, India

GitHub: Saad Sayyed GitHub