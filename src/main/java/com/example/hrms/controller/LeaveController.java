package com.example.hrms.controller;

import com.example.hrms.dto.LeaveDTO;
import com.example.hrms.model.Leave;
import com.example.hrms.model.User;
import com.example.hrms.repository.UserRepository;
import com.example.hrms.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public LeaveDTO applyLeave(@RequestBody LeaveDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getEmployeeId() == null) {
            throw new RuntimeException("No employee linked to this user");
        }
        // Override employeeId from JWT token - don't trust request body
        dto.setEmployeeId(user.getEmployeeId());
        Leave leave = leaveService.applyLeave(dto);
        return convertToResponseDTO(leave);
    }

    @GetMapping("/my-leaves")
    // REMOVED @PreAuthorize - let SecurityConfig handle authentication
    public List<LeaveDTO> getMyLeaves() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        System.out.println("Getting leaves for user: " + username);
        return leaveService.getLeavesByUsername(username)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<LeaveDTO> getAllLeaves() {
        return leaveService.getAllLeaves()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LeaveDTO> getEmployeeLeaves(@PathVariable Long employeeId) {
        return leaveService.getEmployeeLeaves(employeeId)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveDTO approveLeave(@PathVariable Long id) {
        Leave leave = leaveService.approveLeave(id);
        return convertToResponseDTO(leave);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveDTO rejectLeave(@PathVariable Long id) {
        Leave leave = leaveService.rejectLeave(id);
        return convertToResponseDTO(leave);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveDTO updateLeave(@PathVariable Long id, @RequestBody LeaveDTO dto) {
        Leave leave = leaveService.updateLeave(id, dto);
        return convertToResponseDTO(leave);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteLeave(@PathVariable Long id) {
        leaveService.deleteLeave(id);
        return "Leave deleted successfully";
    }

    @GetMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LeaveDTO> filterLeaves(@RequestParam(required = false) Long employeeId,
                                       @RequestParam(required = false) String status) {
        return leaveService.filterLeaves(employeeId, status)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private LeaveDTO convertToResponseDTO(Leave leave) {
        LeaveDTO dto = new LeaveDTO();
        dto.setId(leave.getId());
        dto.setEmployeeId(leave.getEmployeeId());
        dto.setStartDate(leave.getStartDate());
        dto.setEndDate(leave.getEndDate());
        dto.setReason(leave.getReason());
        dto.setStatus(leave.getStatus());
        return dto;
    }
}