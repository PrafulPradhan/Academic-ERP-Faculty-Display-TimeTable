package com.iiitb.erp.dto;

import java.util.List;

/**
 * Response for GET /api/faculty/courses/{courseId}/students (and Admin equivalent).
 */
public record CourseStudentsResponse(
    Integer courseId,
    String courseCode,
    String courseName,
    Integer credits,
    Integer year,
    String term,
    Integer capacity,
    long enrolledCount,
    List<SpecialisationSummaryDto> specialisations,
    List<ScheduleSlotDto> schedules,
    List<EnrolledStudentDto> students
) {}
