package com.iiitb.erp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.erp.dto.CreateScheduleRequest;
import com.iiitb.erp.dto.EnrollStudentRequest;
import com.iiitb.erp.dto.UpdateUserRoleRequest;
import com.iiitb.erp.repository.UserAccountRepository;
import com.iiitb.erp.security.JwtService;
import com.iiitb.erp.security.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminRbacAndConflictIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken() {
        var admin = userAccountRepository.findByEmailIgnoreCaseWithEmployee("pcaps.personal@gmail.com").orElseThrow();
        return jwtService.generateToken(admin);
    }

    @Test
    void adminOverviewAndInspectionWorkWhileFacultyEndpointsAreDenied() throws Exception {
        String token = adminToken();

        mockMvc.perform(get("/api/admin/overview").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFaculty").value(4))
                .andExpect(jsonPath("$.totalCourses").value(4));

        mockMvc.perform(get("/api/admin/faculty/1/timetable").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facultyName").value("Praful Pradhan"));

        // Strict RBAC separation: Admin calling faculty-only endpoint gets 403
        mockMvc.perform(get("/api/faculty/timetable").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminScheduleDetectsRoomAndFacultyTimeConflictsAndBadInputs() throws Exception {
        String token = adminToken();

        // 1. Valid non-clashing slot succeeds (201)
        var validReq = new CreateScheduleRequest(2, "FRIDAY", "15:00 - 16:30", "B-101", "Aryabhata Block");
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.day").value("FRIDAY"))
                .andExpect(jsonPath("$.room").value("B-101"));

        // 2. Room time clash on MONDAY C-101 (CS513 has 09:30 - 11:00) -> 409 Conflict
        var roomClash = new CreateScheduleRequest(5, "MONDAY", "10:00 - 11:30", "C-101", "Ramanujan Block");
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomClash)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_TIME_CONFLICT"));

        // 3. Faculty time clash (Praful teaches CS513 on MONDAY 09:30-11:00 and CS511; adding MONDAY 10:00-11:30 to CS511 in another room)
        var facultyClash = new CreateScheduleRequest(2, "MONDAY", "10:00 - 11:30", "Z-999", "Innovation Lab");
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facultyClash)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FACULTY_TIME_CONFLICT"));

        // 4. Invalid time range -> 400 Bad Request
        var invalidTime = new CreateScheduleRequest(2, "WEDNESDAY", "14:00 - 12:00", "A-101", "Aryabhata Block");
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidTime)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_TIME_RANGE"));

        // 5. Missing fields -> 400 VALIDATION_FAILED
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.courseId").exists());
    }

    @Test
    void adminEnrollmentCapacityDuplicateAndSelfLockoutChecksReturn4xx() throws Exception {
        String token = adminToken();

        // Duplicate enrollment (student 1 already in course 1) -> 409
        var duplicate = new EnrollStudentRequest(1, 1, "dup");
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_ENROLLED"));

        // Course 4 (CS705) has capacity=1 in test-data.sql; first enrollment succeeds, second exceeds capacity
        var first = new EnrollStudentRequest(1, 4, "first");
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated());

        var second = new EnrollStudentRequest(2, 4, "over capacity");
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(second)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURSE_CAPACITY_EXCEEDED"));

        // Admin self-lockout protection -> 400
        var lockout = new UpdateUserRoleRequest(Role.ADMIN, false);
        mockMvc.perform(patch("/api/admin/users/1")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lockout)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SELF_LOCKOUT_PREVENTED"));
    }
}
