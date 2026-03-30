package com.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    /**
     * Returns currently logged-in username
     */
    @GetMapping("/me")
    public String currentUser(Authentication authentication) {
        return authentication.getName();
    }
}