package com.iiitb.erp.service;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.entity.*;
import com.iiitb.erp.exception.BadRequestException;
import com.iiitb.erp.exception.ForbiddenAccessException;
import com.iiitb.erp.exception.ResourceNotFoundException;
import com.iiitb.erp.mapper.TimetableMapper;
import com.iiitb.erp.repository.*;
import com.iiitb.erp.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service for Problem Statement 3.4: Faculty Display TimeTable.
 * Resolves the logged-in faculty's courses, specializations, room schedules, and enrolled students.
 */
@Service
public class FacultyTimetableService {

    private final EmployeeRepository employeeRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseRepository courseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final TimetableMapper mapper;

    public FacultyTimetableService(
            EmployeeRepository employeeRepository,
            FacultyCourseRepository facultyCourseRepository,
            CourseRepository courseRepository,
            CourseScheduleRepository courseScheduleRepository,
            SpecialisationCourseRepository specialisationCourseRepository,
            StudentCourseRepository studentCourseRepository,
            TimetableMapper mapper) {
        this.employeeRepository = employeeRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseRepository = courseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.specialisationCourseRepository = specialisationCourseRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public FacultyTimetableResponse getMyTimetable(AuthenticatedUser principal) {
        if (principal.employeeId() == null) {
            throw new ForbiddenAccessException(
                    "FACULTY_PROFILE_MISSING",
                    "Your account is not linked to a teaching faculty profile."
            );
        }
        Employee faculty = employeeRepository.findByIdWithDepartment(principal.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FACULTY_NOT_FOUND",
                        "Faculty record with ID " + principal.employeeId() + " was not found."
                ));
        return buildTimetableForEmployee(faculty);
    }

    @Transactional(readOnly = true)
    public CourseStudentsResponse getStudentsForFacultyCourse(AuthenticatedUser principal, Integer courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BadRequestException("INVALID_COURSE_ID", "Course ID must be a positive integer.");
        }
        if (principal.employeeId() == null) {
            throw new ForbiddenAccessException(
                    "FACULTY_PROFILE_MISSING",
                    "Your account is not linked to a teaching faculty profile."
            );
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "COURSE_NOT_FOUND",
                        "Course with ID " + courseId + " was not found."
                ));

        boolean teachesCourse = facultyCourseRepository.existsByEmployeeEmployeeIdAndCourseCourseId(
                principal.employeeId(), courseId);
        if (!teachesCourse) {
            throw new ForbiddenAccessException(
                    "COURSE_ACCESS_DENIED",
                    "Access denied: you are not assigned to teach course " + course.getCourseCode() + "."
            );
        }

        return buildCourseStudentsResponse(course);
    }

    /**
     * Shared builder used both by FacultyTimetableService and AdminManagementService.
     */
    @Transactional(readOnly = true)
    public FacultyTimetableResponse buildTimetableForEmployee(Employee faculty) {
        List<FacultyCourse> assignments = facultyCourseRepository.findByEmployeeIdWithCourse(faculty.getEmployeeId());
        if (assignments.isEmpty()) {
            return new FacultyTimetableResponse(
                    faculty.getEmployeeId(),
                    faculty.getFullName(),
                    faculty.getEmail(),
                    faculty.getTitle(),
                    faculty.getDepartment() != null ? faculty.getDepartment().getName() : null,
                    0,
                    0,
                    0L,
                    List.of(),
                    List.of()
            );
        }

        List<Course> courses = assignments.stream().map(FacultyCourse::getCourse).toList();
        List<Integer> courseIds = courses.stream().map(Course::getCourseId).toList();

        Map<Integer, List<SpecialisationSummaryDto>> specsByCourse = specialisationCourseRepository
                .findByCourseIdInWithSpecialisation(courseIds)
                .stream()
                .collect(Collectors.groupingBy(
                        sc -> sc.getCourse().getCourseId(),
                        Collectors.mapping(sc -> mapper.toSpecialisationSummary(sc.getSpecialisation()), Collectors.toList())
                ));

        Map<Integer, List<CourseSchedule>> schedulesByCourse = courseScheduleRepository
                .findByCourseIdInWithCourse(courseIds)
                .stream()
                .collect(Collectors.groupingBy(cs -> cs.getCourse().getCourseId()));

        Map<Integer, Long> enrollmentCounts = new HashMap<>();
        for (Object[] row : studentCourseRepository.countEnrollmentsByCourseIds(courseIds)) {
            enrollmentCounts.put((Integer) row[0], ((Number) row[1]).longValue());
        }

        Comparator<CourseSchedule> scheduleComparator = Comparator
                .comparingInt((CourseSchedule cs) -> TimeSlotUtils.daySortOrder(cs.getDay()))
                .thenComparing(cs -> TimeSlotUtils.extractStartTimeOrMidnight(cs.getTime()))
                .thenComparing(cs -> cs.getCourse().getCourseCode());

        List<FacultyCourseSummaryDto> courseSummaries = new ArrayList<>();
        List<TimetableEntryDto> timetableEntries = new ArrayList<>();
        long totalEnrollments = 0L;

        for (Course c : courses) {
            List<SpecialisationSummaryDto> courseSpecs = specsByCourse.getOrDefault(c.getCourseId(), List.of());
            List<CourseSchedule> rawSlots = new ArrayList<>(schedulesByCourse.getOrDefault(c.getCourseId(), List.of()));
            rawSlots.sort(scheduleComparator);

            List<ScheduleSlotDto> slotDtos = rawSlots.stream()
                    .map(mapper::toScheduleSlot)
                    .toList();

            long enrolled = enrollmentCounts.getOrDefault(c.getCourseId(), 0L);
            totalEnrollments += enrolled;

            courseSummaries.add(new FacultyCourseSummaryDto(
                    c.getCourseId(),
                    c.getCourseCode(),
                    c.getName(),
                    c.getDescription(),
                    c.getYear(),
                    c.getTerm(),
                    c.getCredits(),
                    c.getCapacity(),
                    enrolled,
                    courseSpecs,
                    slotDtos
            ));

            for (CourseSchedule cs : rawSlots) {
                timetableEntries.add(new TimetableEntryDto(
                        cs.getId(),
                        c.getCourseId(),
                        c.getCourseCode(),
                        c.getName(),
                        c.getCredits(),
                        c.getYear(),
                        c.getTerm(),
                        cs.getDay().toUpperCase(),
                        cs.getTime(),
                        cs.getRoom(),
                        cs.getBuilding(),
                        courseSpecs,
                        enrolled,
                        c.getCapacity()
                ));
            }
        }

        timetableEntries.sort(
                Comparator.comparingInt((TimetableEntryDto e) -> TimeSlotUtils.daySortOrder(e.day()))
                        .thenComparing(e -> TimeSlotUtils.extractStartTimeOrMidnight(e.time()))
                        .thenComparing(TimetableEntryDto::courseCode)
        );

        return new FacultyTimetableResponse(
                faculty.getEmployeeId(),
                faculty.getFullName(),
                faculty.getEmail(),
                faculty.getTitle(),
                faculty.getDepartment() != null ? faculty.getDepartment().getName() : null,
                courseSummaries.size(),
                timetableEntries.size(),
                totalEnrollments,
                courseSummaries,
                timetableEntries
        );
    }

    /**
     * Shared builder for course details + enrolled student roster.
     */
    @Transactional(readOnly = true)
    public CourseStudentsResponse buildCourseStudentsResponse(Course course) {
        Integer courseId = course.getCourseId();

        List<SpecialisationSummaryDto> specs = specialisationCourseRepository
                .findByCourseIdWithSpecialisation(courseId)
                .stream()
                .map(sc -> mapper.toSpecialisationSummary(sc.getSpecialisation()))
                .toList();

        List<ScheduleSlotDto> schedules = courseScheduleRepository.findByCourseCourseId(courseId)
                .stream()
                .sorted(Comparator
                        .comparingInt((CourseSchedule cs) -> TimeSlotUtils.daySortOrder(cs.getDay()))
                        .thenComparing(cs -> TimeSlotUtils.extractStartTimeOrMidnight(cs.getTime())))
                .map(mapper::toScheduleSlot)
                .toList();

        List<EnrolledStudentDto> students = studentCourseRepository
                .findByCourseIdWithStudentDetails(courseId)
                .stream()
                .map(mapper::toEnrolledStudent)
                .toList();

        return new CourseStudentsResponse(
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getCredits(),
                course.getYear(),
                course.getTerm(),
                course.getCapacity(),
                students.size(),
                specs,
                schedules,
                students
        );
    }
}
