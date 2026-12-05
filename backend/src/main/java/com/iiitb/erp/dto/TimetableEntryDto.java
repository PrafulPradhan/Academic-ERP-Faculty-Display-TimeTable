package com.iiitb.erp.dto;

import java.util.List;

/**
 * Single timetable cell/row representing one scheduled session of a course.
 */
public record TimetableEntryDto(
    Integer scheduleId,
    Integer courseId,
    String courseCode,
    String courseName,
    Integer credits,
    Integer year,
    String term,
    String day,
    String time,
    String room,
    String building,
    List<SpecialisationSummaryDto> specialisations,
    long enrolledCount,
    Integer capacity
) {}
