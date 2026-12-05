package com.iiitb.erp.dto;

import com.iiitb.erp.security.Role;
import java.time.Instant;
import java.util.List;

/**
 * Aggregated Admin dashboard overview DTOs.
 */
public record AdminOverviewDto(
    long totalFaculty,
    long totalCourses,
    long totalStudents,
    long totalSchedules,
    long totalUsers,
    List<AdminFacultyDto> facultyList,
    List<AdminCourseDto> courses,
    List<AdminStudentDto> students,
    List<AdminUserDto> users
) {
    public record AdminFacultyDto(
        Integer employeeId,
        String fullName,
        String email,
        String title,
        String departmentName,
        int assignedCourseCount
    ) {}

    public record AdminCourseDto(
        Integer courseId,
        String courseCode,
        String name,
        Integer year,
        String term,
        Integer credits,
        Integer capacity,
        long enrolledCount,
        List<String> facultyNames,
        List<Integer> facultyIds,
        List<SpecialisationSummaryDto> specialisations,
        List<ScheduleSlotDto> schedules
    ) {}

    public record AdminStudentDto(
        Integer studentId,
        String rollNumber,
        String fullName,
        String email,
        String domainProgram,
        String domainBatch,
        String specialisationCode
    ) {}

    public record AdminUserDto(
        Integer userId,
        String email,
        String fullName,
        Role role,
        boolean active,
        Integer employeeId,
        String employeeName,
        Instant lastLoginAt
    ) {}
}
