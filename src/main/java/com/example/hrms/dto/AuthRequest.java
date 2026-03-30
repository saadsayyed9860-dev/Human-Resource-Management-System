package com.example.hrms.dto;

import lombok.Data;

/**
 * Used when user sends login request
 */
@Data
public class AuthRequest {

    private String username;
    private String password;
}
