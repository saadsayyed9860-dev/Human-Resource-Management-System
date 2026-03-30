package com.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Salary Entity
 * Stores salary details of employees
 */
@Entity
@Table(name = "salaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference to employee
    private Long employeeId;

    // Salary month
    private String month;

    // Salary year
    private int year;

    // Basic salary amount
    private Double amount;

    // Date when salary was paid
    private LocalDate paymentDate;
}
