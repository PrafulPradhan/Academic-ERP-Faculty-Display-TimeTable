package com.iiitb.erp.dto;

import com.iiitb.erp.security.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
    @NotNull(message = "role is required")
    Role role,

    @NotNull(message = "active flag is required")
    Boolean active
) {}
