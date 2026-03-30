package com.example.hrms.service;

import com.example.hrms.dto.LeaveDTO;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.exception.ValidationException;
import com.example.hrms.model.Employee;
import com.example.hrms.model.Leave;
import com.example.hrms.model.User;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.LeaveRepository;
import com.example.hrms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public Leave applyLeave(LeaveDTO dto) {
        // Validate employee exists
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

        // Validate dates
        validateLeaveDates(dto.getStartDate(), dto.getEndDate());

        // Check for overlapping leaves (optional but recommended)
        checkForOverlappingLeaves(dto.getEmployeeId(), dto.getStartDate(), dto.getEndDate());

        Leave leave = new Leave();
        leave.setEmployeeId(dto.getEmployeeId());
        leave.setStartDate(dto.getStartDate());
        leave.setEndDate(dto.getEndDate());
        leave.setReason(dto.getReason());
        leave.setStatus("PENDING");
        return leaveRepository.save(leave);
    }

    private void validateLeaveDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start date and end date are required");
        }

        if (endDate.isBefore(startDate)) {
            throw new ValidationException("End date cannot be before start date");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Start date cannot be in the past");
        }

        // Optional: Add maximum leave duration validation
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (days > 30) {
            throw new ValidationException("Leave cannot exceed 30 days");
        }
    }

    private void checkForOverlappingLeaves(Long employeeId, LocalDate startDate, LocalDate endDate) {
        List<Leave> existingLeaves = leaveRepository.findByEmployeeId(employeeId);

        for (Leave leave : existingLeaves) {
            if (leave.getStatus().equals("APPROVED") || leave.getStatus().equals("PENDING")) {
                // Check for date overlap
                if (!(endDate.isBefore(leave.getStartDate()) || startDate.isAfter(leave.getEndDate()))) {
                    throw new ValidationException("Leave dates overlap with existing " +
                            leave.getStatus().toLowerCase() + " leave");
                }
            }
        }
    }

    public List<Leave> getLeavesByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        Long employeeId = user.getEmployeeId();
        if (employeeId == null) {
            throw new ValidationException("No employee linked to this user");
        }

        return leaveRepository.findByEmployeeId(employeeId);
    }

    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public List<Leave> getEmployeeLeaves(Long employeeId) {
        // Validate employee exists
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }
        return leaveRepository.findByEmployeeId(employeeId);
    }

    public Leave approveLeave(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with id: " + id));

        if (!leave.getStatus().equals("PENDING")) {
            throw new ValidationException("Only pending leaves can be approved");
        }

        leave.setStatus("APPROVED");
        return leaveRepository.save(leave);
    }

    public Leave rejectLeave(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with id: " + id));

        if (!leave.getStatus().equals("PENDING")) {
            throw new ValidationException("Only pending leaves can be rejected");
        }

        leave.setStatus("REJECTED");
        return leaveRepository.save(leave);
    }

    public Leave updateLeave(Long id, LeaveDTO dto) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with id: " + id));

        // Only allow updates on pending leaves
        if (!leave.getStatus().equals("PENDING")) {
            throw new ValidationException("Cannot update leave that is already " + leave.getStatus().toLowerCase());
        }

        validateLeaveDates(dto.getStartDate(), dto.getEndDate());

        leave.setStartDate(dto.getStartDate());
        leave.setEndDate(dto.getEndDate());
        leave.setReason(dto.getReason());

        return leaveRepository.save(leave);
    }

    public void deleteLeave(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with id: " + id));

        // Allow deletion of any leave (or restrict based on your business logic)
        leaveRepository.deleteById(id);
    }

    public List<Leave> filterLeaves(Long employeeId, String status) {
        List<Leave> allLeaves = leaveRepository.findAll();

        return allLeaves.stream()
                .filter(leave -> employeeId == null || leave.getEmployeeId().equals(employeeId))
                .filter(leave -> status == null || leave.getStatus().equals(status))
                .collect(Collectors.toList());
    }
}