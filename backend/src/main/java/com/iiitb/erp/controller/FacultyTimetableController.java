package com.iiitb.erp.controller;

import com.iiitb.erp.dto.CourseStudentsResponse;
import com.iiitb.erp.dto.FacultyTimetableResponse;
import com.iiitb.erp.security.AuthenticatedUser;
import com.iiitb.erp.service.FacultyTimetableService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Faculty endpoints for Problem Statement 3.4: Display TimeTable and Course Student Roster.
 */
@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasRole('FACULTY')")
public class FacultyTimetableController {

    private final FacultyTimetableService facultyTimetableService;

    public FacultyTimetableController(FacultyTimetableService facultyTimetableService) {
        this.facultyTimetableService = facultyTimetableService;
    }

    @GetMapping("/timetable")
    public ResponseEntity<FacultyTimetableResponse> getMyTimetable(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(facultyTimetableService.getMyTimetable(principal));
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<CourseStudentsResponse> getCourseStudents(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable Integer courseId) {
        return ResponseEntity.ok(facultyTimetableService.getStudentsForFacultyCourse(principal, courseId));
    }
}
