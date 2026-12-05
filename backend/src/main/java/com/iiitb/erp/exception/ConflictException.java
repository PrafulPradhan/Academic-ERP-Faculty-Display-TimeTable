package com.iiitb.erp.exception;

/**
 * Thrown when a business rule conflict occurs (room clash, faculty time clash, capacity exceeded, duplicate). Maps to HTTP 409.
 */
public class ConflictException extends RuntimeException {
    private final String code;

    public ConflictException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
