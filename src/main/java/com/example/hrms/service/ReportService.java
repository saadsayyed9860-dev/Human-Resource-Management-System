package com.example.hrms.service;

import com.example.hrms.model.Employee;
import com.example.hrms.model.Leave;
import com.example.hrms.model.Salary;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.LeaveRepository;
import com.example.hrms.repository.SalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final EmployeeRepository employeeRepository;
    private final LeaveRepository leaveRepository;
    private final SalaryRepository salaryRepository;

    // Helper to safely escape CSV fields containing commas, quotes, or newlines
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public ByteArrayInputStream generateEmployeeReport() {
        List<Employee> employees = employeeRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        writer.println("ID,Name,Email,Department,Designation,Salary");

        for (Employee emp : employees) {
            writer.printf("%d,%s,%s,%s,%s,%.2f%n",
                    emp.getId(),
                    escapeCsv(emp.getName()),
                    escapeCsv(emp.getEmail()),
                    escapeCsv(emp.getDepartment()),
                    escapeCsv(emp.getDesignation()),
                    emp.getSalary()
            );
        }

        writer.flush();
        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream generateLeaveReport() {
        List<Leave> leaves = leaveRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        writer.println("ID,Employee ID,Start Date,End Date,Reason,Status");

        for (Leave leave : leaves) {
            writer.printf("%d,%d,%s,%s,%s,%s%n",
                    leave.getId(),
                    leave.getEmployeeId(),
                    leave.getStartDate(),
                    leave.getEndDate(),
                    escapeCsv(leave.getReason()),
                    leave.getStatus()
            );
        }

        writer.flush();
        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream generateSalaryReport() {
        List<Salary> salaries = salaryRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        writer.println("ID,Employee ID,Month,Year,Amount,Payment Date");

        for (Salary salary : salaries) {
            writer.printf("%d,%d,%s,%d,%.2f,%s%n",
                    salary.getId(),
                    salary.getEmployeeId(),
                    salary.getMonth(),
                    salary.getYear(),
                    salary.getAmount(),
                    salary.getPaymentDate()
            );
        }

        writer.flush();
        return new ByteArrayInputStream(out.toByteArray());
    }
}