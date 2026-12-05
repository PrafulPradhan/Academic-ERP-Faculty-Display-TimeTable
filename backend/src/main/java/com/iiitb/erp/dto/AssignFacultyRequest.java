package com.iiitb.erp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignFacultyRequest(
    @NotNull(message = "employeeId is required")
    @Positive(message = "employeeId must be positive")
    Integer employeeId,

    @NotNull(message = "courseId is required")
    @Positive(message = "courseId must be positive")
    Integer courseId
) {}
