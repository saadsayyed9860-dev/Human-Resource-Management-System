package com.example.hrms.service;

import com.example.hrms.dto.SalaryDTO;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.exception.ValidationException;
import com.example.hrms.model.Salary;
import com.example.hrms.model.User;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.SalaryRepository;
import com.example.hrms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryRepository salaryRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public Salary saveSalary(SalaryDTO dto) {
        // Validate employee exists
        if (!employeeRepository.existsById(dto.getEmployeeId())) {
            throw new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId());
        }

        // Validate month/year
        validateSalaryMonthYear(dto.getMonth(), dto.getYear());

        // Check for duplicate salary entry
        checkForDuplicateSalary(dto.getEmployeeId(), dto.getMonth(), dto.getYear());

        Salary salary = new Salary();
        salary.setEmployeeId(dto.getEmployeeId());
        salary.setMonth(dto.getMonth());
        salary.setYear(dto.getYear());
        salary.setAmount(dto.getAmount());
        salary.setPaymentDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now());

        return salaryRepository.save(salary);
    }

    private void validateSalaryMonthYear(String month, int year) {
        try {
            // Validate month is valid enum
            YearMonth yearMonth = YearMonth.of(year, java.time.Month.valueOf(month));

            // Optional: Don't allow future months
            YearMonth currentYearMonth = YearMonth.now();
            if (yearMonth.isAfter(currentYearMonth)) {
                throw new ValidationException("Salary cannot be added for future months");
            }
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid month format. Use Month enum (e.g., JANUARY, FEBRUARY)");
        }
    }

    private void checkForDuplicateSalary(Long employeeId, String month, int year) {
        List<Salary> existingSalaries = salaryRepository.findByEmployeeId(employeeId);

        boolean exists = existingSalaries.stream()
                .anyMatch(s -> s.getMonth().equals(month) && s.getYear() == year);

        if (exists) {
            throw new ValidationException("Salary already exists for " + month + " " + year);
        }
    }

    public List<Salary> getSalariesByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Long employeeId = user.getEmployeeId();
        if (employeeId == null) {
            throw new ValidationException("No employee linked to this user");
        }

        return salaryRepository.findByEmployeeId(employeeId);
    }

    public List<Salary> getAllSalaries() {
        return salaryRepository.findAll();
    }

    public Salary getSalaryById(Long id) {
        return salaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary not found with id: " + id));
    }

    public Salary updateSalary(Long id, SalaryDTO dto) {
        Salary salary = salaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary not found with id: " + id));

        validateSalaryMonthYear(dto.getMonth(), dto.getYear());

        // If month/year changed, check for duplicates
        if (!salary.getMonth().equals(dto.getMonth()) || salary.getYear() != dto.getYear()) {
            checkForDuplicateSalary(salary.getEmployeeId(), dto.getMonth(), dto.getYear());
        }

        salary.setMonth(dto.getMonth());
        salary.setYear(dto.getYear());
        salary.setAmount(dto.getAmount());
        salary.setPaymentDate(dto.getPaymentDate());

        return salaryRepository.save(salary);
    }

    public void deleteSalary(Long id) {
        if (!salaryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Salary not found with id: " + id);
        }
        salaryRepository.deleteById(id);
    }
}