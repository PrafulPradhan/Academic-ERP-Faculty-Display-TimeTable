package com.iiitb.erp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateScheduleRequest(
    @NotNull(message = "courseId is required")
    @Positive(message = "courseId must be positive")
    Integer courseId,

    @NotBlank(message = "day is required")
    String day,

    @NotBlank(message = "time slot is required (e.g., 09:30 - 11:00)")
    @Size(max = 40, message = "time slot cannot exceed 40 characters")
    String time,

    @NotBlank(message = "room is required")
    @Size(max = 30, message = "room cannot exceed 30 characters")
    String room,

    @NotBlank(message = "building is required")
    @Size(max = 80, message = "building cannot exceed 80 characters")
    String building
) {}
