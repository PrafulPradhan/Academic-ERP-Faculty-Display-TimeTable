package com.iiitb.erp.exception;

/**
 * Thrown when an authenticated user lacks ownership or role authorization for a resource. Maps to HTTP 403.
 */
public class ForbiddenAccessException extends RuntimeException {
    private final String code;

    public ForbiddenAccessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
