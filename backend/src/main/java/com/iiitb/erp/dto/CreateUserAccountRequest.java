package com.iiitb.erp.dto;

import com.iiitb.erp.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserAccountRequest(
    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 150, message = "email cannot exceed 150 characters")
    String email,

    @NotBlank(message = "fullName is required")
    @Size(max = 120, message = "fullName cannot exceed 120 characters")
    String fullName,

    @NotNull(message = "role is required")
    Role role,

    Integer employeeId
) {}
