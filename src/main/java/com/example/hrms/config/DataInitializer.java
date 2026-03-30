package com.example.hrms.config;

import com.example.hrms.model.Employee;
import com.example.hrms.model.Role;
import com.example.hrms.model.User;
import com.example.hrms.repository.EmployeeRepository;  // Make sure this path is correct
import com.example.hrms.repository.UserRepository;      // Make sure this path is correct
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, EmployeeRepository employeeRepository) {
        return args -> {
            // Admin user
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .employeeId(null)
                        .build();
                userRepository.save(admin);
                System.out.println("Admin user created");
            }

            // Employee user
            if (userRepository.findByUsername("employee").isEmpty()) {
                // Create employee if none exists
                if (employeeRepository.count() == 0) {
                    Employee emp = new Employee();
                    emp.setName("John Doe");
                    emp.setEmail("john@example.com");
                    emp.setDepartment("IT");
                    emp.setDesignation("Developer");
                    emp.setSalary(50000.0);
                    employeeRepository.save(emp);
                }

                Employee employee = employeeRepository.findAll().get(0);
                User empUser = User.builder()
                        .username("employee")
                        .password(passwordEncoder.encode("emp123"))
                        .role(Role.EMPLOYEE)
                        .employeeId(employee.getId())
                        .build();
                userRepository.save(empUser);
                System.out.println("Employee user created");
            }
        };
    }
}