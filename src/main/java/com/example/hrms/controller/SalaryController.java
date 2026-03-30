package com.example.hrms.controller;

import com.example.hrms.dto.SalaryDTO;
import com.example.hrms.model.Salary;
import com.example.hrms.service.SalaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/salaries")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    @GetMapping("/my-salary")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<SalaryDTO> getMySalary() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return salaryService.getSalariesByUsername(username)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public SalaryDTO addSalary(@RequestBody SalaryDTO dto) {
        Salary salary = salaryService.saveSalary(dto);
        return convertToDTO(salary);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SalaryDTO> getAllSalaries() {
        return salaryService.getAllSalaries()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SalaryDTO getSalaryById(@PathVariable Long id) {
        Salary salary = salaryService.getSalaryById(id);
        return convertToDTO(salary);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SalaryDTO updateSalary(@PathVariable Long id, @RequestBody SalaryDTO dto) {
        Salary salary = salaryService.updateSalary(id, dto);
        return convertToDTO(salary);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSalary(@PathVariable Long id) {
        salaryService.deleteSalary(id);
        return "Salary deleted successfully";
    }

    private SalaryDTO convertToDTO(Salary salary) {
        SalaryDTO dto = new SalaryDTO();
        dto.setId(salary.getId());
        dto.setEmployeeId(salary.getEmployeeId());
        dto.setMonth(salary.getMonth());
        dto.setYear(salary.getYear());
        dto.setAmount(salary.getAmount());
        dto.setPaymentDate(salary.getPaymentDate());
        return dto;
    }
}