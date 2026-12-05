package com.iiitb.erp.dto;

import com.iiitb.erp.security.Role;

/**
 * Authenticated user profile returned by /api/auth/me.
 */
public record UserProfileResponse(
    Integer userId,
    String email,
    String fullName,
    Role role,
    Integer employeeId,
    String employeeTitle,
    String departmentName
) {}
