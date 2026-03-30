package com.example.hrms.service;

import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.model.Employee;
import com.example.hrms.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service layer for Employee
 * Contains business logic
 */
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    // Add new employee
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }


    // Get employee by ID
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found with id: " + id));
    }

    /**
     * Update existing employee details
     * @param id employee id
     * @param updatedEmployee new data coming from request
     * @return updated employee object
     */
    public Employee updateEmployee(Long id, Employee updatedEmployee) {

        // Find employee from DB
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Update fields
        employee.setName(updatedEmployee.getName());
        employee.setEmail(updatedEmployee.getEmail());
        employee.setDepartment(updatedEmployee.getDepartment());
        employee.setDesignation(updatedEmployee.getDesignation());
        employee.setSalary(updatedEmployee.getSalary());

        // Save updated employee
        return employeeRepository.save(employee);
    }

    /**
     * Returns paginated employees
     */
    public Page<Employee> getEmployeesPaged(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }


    // Delete employee
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }
}