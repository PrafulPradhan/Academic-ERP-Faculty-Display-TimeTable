package com.iiitb.erp.security;

import java.security.Principal;

/**
 * Security principal placed into Spring SecurityContext after JWT validation.
 */
public record AuthenticatedUser(
    Integer userId,
    String email,
    String fullName,
    Role role,
    Integer employeeId
) implements Principal {

    @Override
    public String getName() {
        return email;
    }
}
