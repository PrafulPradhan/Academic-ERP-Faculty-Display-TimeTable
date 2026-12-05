package com.iiitb.erp.dto;

import java.math.BigDecimal;

/**
 * Student row displayed when a faculty member selects a specific course.
 */
public record EnrolledStudentDto(
    Integer studentId,
    String rollNumber,
    String fullName,
    String email,
    BigDecimal cgpa,
    Integer totalCredits,
    Integer graduationYear,
    String domainProgram,
    String domainBatch,
    String specialisationCode,
    String specialisationName,
    String comments
) {}
