package com.iiitb.erp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EnrollStudentRequest(
    @NotNull(message = "studentId is required")
    @Positive(message = "studentId must be positive")
    Integer studentId,

    @NotNull(message = "courseId is required")
    @Positive(message = "courseId must be positive")
    Integer courseId,

    @Size(max = 255, message = "comments cannot exceed 255 characters")
    String comments
) {}
