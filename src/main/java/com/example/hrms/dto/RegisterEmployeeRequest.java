package com.example.hrms.dto;

import lombok.Data;

@Data
public class RegisterEmployeeRequest {
    private String email;
    private String username;
    private String password;
}