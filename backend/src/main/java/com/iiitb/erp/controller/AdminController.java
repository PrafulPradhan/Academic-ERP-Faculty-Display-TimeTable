package com.iiitb.erp.controller;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.dto.AdminOverviewDto.AdminUserDto;
import com.iiitb.erp.security.AuthenticatedUser;
import com.iiitb.erp.service.AdminManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Admin RBAC endpoints for inspecting all faculty timetables and managing schedules,
 * assignments, student enrollments, and OAuth access roles.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminManagementService adminManagementService;

    public AdminController(AdminManagementService adminManagementService) {
        this.adminManagementService = adminManagementService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewDto> getOverview() {
        return ResponseEntity.ok(adminManagementService.getOverview());
    }

    @GetMapping("/faculty/{employeeId}/timetable")
    public ResponseEntity<FacultyTimetableResponse> getFacultyTimetable(@PathVariable Integer employeeId) {
        return ResponseEntity.ok(adminManagementService.getFacultyTimetable(employeeId));
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<CourseStudentsResponse> getCourseStudents(@PathVariable Integer courseId) {
        return ResponseEntity.ok(adminManagementService.getCourseStudents(courseId));
    }

    @PostMapping("/schedules")
    public ResponseEntity<ScheduleSlotDto> addSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.addCourseSchedule(request));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Integer scheduleId) {
        adminManagementService.deleteSchedule(scheduleId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/faculty-courses")
    public ResponseEntity<Void> assignFaculty(@Valid @RequestBody AssignFacultyRequest request) {
        adminManagementService.assignFacultyToCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/enrollments")
    public ResponseEntity<Void> enrollStudent(@Valid @RequestBody EnrollStudentRequest request) {
        adminManagementService.enrollStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/users")
    public ResponseEntity<AdminUserDto> createUser(@Valid @RequestBody CreateUserAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.createUserAccount(request));
    }

    @PatchMapping("/users/{userId}")
    public ResponseEntity<AdminUserDto> updateUserRole(
            @PathVariable Integer userId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(adminManagementService.updateUserRole(userId, request, actor));
    }
}
