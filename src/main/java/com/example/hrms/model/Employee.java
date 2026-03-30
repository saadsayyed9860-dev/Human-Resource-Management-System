package com.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String department;

    private String designation;

    private Double salary;

    // Extended fields
    private String contactNo;

    private String gender;

    private String address;

    private String village;

    private String state;

    private String country;

    private String landline;

    private String dateOfBirth;

    private String nationality;

    private Integer status;
}