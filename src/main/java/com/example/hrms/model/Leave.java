package com.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "leaves")
public class Leave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Employee who applied leave
    private Long employeeId;

    private LocalDate startDate;
    private LocalDate endDate;

    private String reason;

    // PENDING / APPROVED / REJECTED
    private String status = "PENDING";
}