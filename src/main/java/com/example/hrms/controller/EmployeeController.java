package com.example.hrms.controller;

import com.example.hrms.dto.EmployeeDTO;
import com.example.hrms.exception.UnauthorizedException;  // FIXED import
import com.example.hrms.mapper.EmployeeMapper;
import com.example.hrms.model.Employee;
import com.example.hrms.model.User;
import com.example.hrms.repository.UserRepository;
import com.example.hrms.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO addEmployee(@Valid @RequestBody EmployeeDTO dto) {
        Employee employee = EmployeeMapper.toEntity(dto);
        Employee savedEmployee = employeeService.saveEmployee(employee);
        return EmployeeMapper.toDTO(savedEmployee);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeDTO> getAllEmployees() {
        return employeeService.getAllEmployees()
                .stream()
                .map(EmployeeMapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public EmployeeDTO getEmployeeById(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Employee employee = employeeService.getEmployeeById(id);

        if (currentUser.getRole().name().equals("EMPLOYEE")) {
            if (currentUser.getEmployeeId() == null || !currentUser.getEmployeeId().equals(id)) {
                throw new UnauthorizedException("You can only view your own data");  // Now works
            }
        }

        return EmployeeMapper.toDTO(employee);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO dto) {
        Employee employee = EmployeeMapper.toEntity(dto);
        Employee updatedEmployee = employeeService.updateEmployee(id, employee);
        return EmployeeMapper.toDTO(updatedEmployee);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "Employee deleted successfully";
    }

    @GetMapping("/paged")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<EmployeeDTO> getEmployeesPaged(Pageable pageable) {
        return employeeService.getEmployeesPaged(pageable)
                .map(EmployeeMapper::toDTO);
    }
}