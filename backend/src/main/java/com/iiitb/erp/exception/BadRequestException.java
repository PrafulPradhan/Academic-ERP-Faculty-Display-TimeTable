package com.iiitb.erp.exception;

/**
 * Thrown when input fails semantic validation (invalid time range, unsupported day, invalid state). Maps to HTTP 400.
 */
public class BadRequestException extends RuntimeException {
    private final String code;

    public BadRequestException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
