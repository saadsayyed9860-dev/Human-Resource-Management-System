package com.example.hrms.controller;

import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.LeaveRepository;
import com.example.hrms.repository.SalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Month;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final EmployeeRepository empRepo;
    private final LeaveRepository leaveRepo;
    private final SalaryRepository salaryRepo;

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Basic counts
        stats.put("totalEmployees", empRepo.count());
        stats.put("totalLeaves", leaveRepo.count());
        stats.put("totalSalaries", salaryRepo.count());

        // Leave statistics by status
        stats.put("pendingLeaves", leaveRepo.countByStatus("PENDING"));
        stats.put("approvedLeaves", leaveRepo.countByStatus("APPROVED"));
        stats.put("rejectedLeaves", leaveRepo.countByStatus("REJECTED"));

        // Current month salary total
        LocalDate now = LocalDate.now();
        String currentMonth = now.getMonth().name(); // Returns "JANUARY", "FEBRUARY", etc.
        int currentYear = now.getYear();

        Double currentMonthSalary = salaryRepo.sumByMonthAndYear(currentMonth, currentYear);
        stats.put("currentMonthSalary", currentMonthSalary != null ? currentMonthSalary : 0.0);

        // Monthly salary summary for current year
        stats.put("monthlySalarySummary", salaryRepo.getMonthlySalarySummary(currentYear));

        return stats;
    }

    @GetMapping("/employee/{employeeId}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public Map<String, Object> getEmployeeSummary(@PathVariable Long employeeId) {
        Map<String, Object> summary = new HashMap<>();

        // Employee's leave summary
        summary.put("totalLeaves", leaveRepo.findByEmployeeId(employeeId).size());
        summary.put("pendingLeaves", leaveRepo.countByEmployeeIdAndStatus(employeeId, "PENDING"));
        summary.put("approvedLeaves", leaveRepo.countByEmployeeIdAndStatus(employeeId, "APPROVED"));
        summary.put("rejectedLeaves", leaveRepo.countByEmployeeIdAndStatus(employeeId, "REJECTED"));

        // Employee's salary summary
        summary.put("totalSalary", salaryRepo.getTotalSalaryByEmployee(employeeId));
        summary.put("salaryRecords", salaryRepo.findByEmployeeId(employeeId).size());

        return summary;
    }
}