package com.example.hrms.exception;

/**
 * Custom exception thrown when a resource
 * (Employee, Leave, Salary etc.) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}