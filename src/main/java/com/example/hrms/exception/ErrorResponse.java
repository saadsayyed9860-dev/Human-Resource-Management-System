package com.example.hrms.exception;

import java.time.LocalDateTime;

/**
 * Standard error response returned by APIs.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;

    public ErrorResponse(int status, String error, LocalDateTime now) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }
}