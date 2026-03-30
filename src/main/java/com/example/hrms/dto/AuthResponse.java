package com.example.hrms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Returned after successful login
 * Contains JWT token
 */
@Data
@AllArgsConstructor
public class AuthResponse {

    private String token;
}
