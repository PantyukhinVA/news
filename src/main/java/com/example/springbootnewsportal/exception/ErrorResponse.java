package com.example.springbootnewsportal.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ErrorResponse {
    private final int status;
    private final String message;
    private final long timestamp;
    private List<String> details;

    public ErrorResponse(int status, String message, long timestamp, List<String> details) {
        this(status, message, timestamp);
        this.details = details;
    }

    public ErrorResponse(int status, String message, long timestamp) {
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }
}
