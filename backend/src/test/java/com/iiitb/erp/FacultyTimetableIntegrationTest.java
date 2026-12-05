package com.iiitb.erp;

import com.iiitb.erp.repository.UserAccountRepository;
import com.iiitb.erp.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FacultyTimetableIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private String tokenFor(String email) {
        var user = userAccountRepository.findByEmailIgnoreCaseWithEmployee(email).orElseThrow();
        return jwtService.generateToken(user);
    }

    @Test
    void unauthenticatedRequestsReturn401JsonWithout500() throws Exception {
        mockMvc.perform(get("/api/faculty/timetable"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/faculty/timetable").header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void disabledUserJwtIsRejectedWith401() throws Exception {
        String disabledToken = tokenFor("disabled.faculty@iiitb.ac.in");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + disabledToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void facultyGetsProfileAndOwnTimetableWithSpecialisationsAndRooms() throws Exception {
        String token = tokenFor("praful0124@gmail.com");

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("FACULTY"))
                .andExpect(jsonPath("$.email").value("praful0124@gmail.com"))
                .andExpect(jsonPath("$.employeeId").value(1));

        mockMvc.perform(get("/api/faculty/timetable").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facultyName").value("Praful Pradhan"))
                .andExpect(jsonPath("$.totalCourses").value(3))
                .andExpect(jsonPath("$.courses[*].courseCode", containsInAnyOrder("CS513", "CS511", "CS705")))
                .andExpect(jsonPath("$.timetableEntries[0].courseCode").value("CS513"))
                .andExpect(jsonPath("$.timetableEntries[0].room").value("C-101"))
                .andExpect(jsonPath("$.timetableEntries[0].building").value("Ramanujan Block"))
                .andExpect(jsonPath("$.timetableEntries[0].specialisations[*].code",
                        containsInAnyOrder("TS-CS", "AI-DS")));
    }

    @Test
    void facultyGetsEnrolledStudentsForAssignedCourseAndHandlesEmptyCourseGracefully() throws Exception {
        String token = tokenFor("praful0124@gmail.com");

        mockMvc.perform(get("/api/faculty/courses/1/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value("CS513"))
                .andExpect(jsonPath("$.enrolledCount").value(2))
                .andExpect(jsonPath("$.students[*].rollNumber", contains("MT2026001", "MT2026002")));

        // CS705 (courseId = 4) has 0 students: must return 200 with empty list, never 500
        mockMvc.perform(get("/api/faculty/courses/4/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value("CS705"))
                .andExpect(jsonPath("$.enrolledCount").value(0))
                .andExpect(jsonPath("$.students", hasSize(0)));
    }

    @Test
    void facultyWithZeroCoursesGetsEmptyTimetableGracefully() throws Exception {
        String meeraToken = tokenFor("meera.iyer@iiitb.ac.in");
        mockMvc.perform(get("/api/faculty/timetable").header("Authorization", "Bearer " + meeraToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCourses").value(0))
                .andExpect(jsonPath("$.courses", hasSize(0)))
                .andExpect(jsonPath("$.timetableEntries", hasSize(0)));
    }

    @Test
    void facultyExceptionFlowsReturn403_404_400InsteadOf500() throws Exception {
        String token = tokenFor("praful0124@gmail.com");

        // Accessing course taught by another faculty (AI501, id=5) -> 403 Forbidden
        mockMvc.perform(get("/api/faculty/courses/5/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COURSE_ACCESS_DENIED"));

        // Accessing nonexistent course -> 404 Not Found
        mockMvc.perform(get("/api/faculty/courses/99999/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COURSE_NOT_FOUND"));

        // Non-numeric courseId -> 400 Bad Request
        mockMvc.perform(get("/api/faculty/courses/abc/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER_TYPE"));

        // Faculty calling Admin endpoint -> 403 Forbidden
        mockMvc.perform(get("/api/admin/overview").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
