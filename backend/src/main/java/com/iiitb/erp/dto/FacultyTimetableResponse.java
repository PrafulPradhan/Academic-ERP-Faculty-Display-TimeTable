package com.iiitb.erp.dto;

import java.util.List;

/**
 * Full timetable payload for a logged-in faculty member (or inspected by Admin).
 */
public record FacultyTimetableResponse(
    Integer employeeId,
    String facultyName,
    String email,
    String title,
    String departmentName,
    int totalCourses,
    int totalWeeklySessions,
    long totalEnrollments,
    List<FacultyCourseSummaryDto> courses,
    List<TimetableEntryDto> timetableEntries
) {}
