package com.iiitb.erp.dto;

import java.util.List;

/**
 * Course summary card for a faculty member's taught courses.
 */
public record FacultyCourseSummaryDto(
    Integer courseId,
    String courseCode,
    String name,
    String description,
    Integer year,
    String term,
    Integer credits,
    Integer capacity,
    long enrolledCount,
    List<SpecialisationSummaryDto> specialisations,
    List<ScheduleSlotDto> schedules
) {}
