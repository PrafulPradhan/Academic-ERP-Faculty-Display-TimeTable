package com.iiitb.erp.service;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.dto.AdminOverviewDto.*;
import com.iiitb.erp.entity.*;
import com.iiitb.erp.exception.BadRequestException;
import com.iiitb.erp.exception.ConflictException;
import com.iiitb.erp.exception.ResourceNotFoundException;
import com.iiitb.erp.mapper.TimetableMapper;
import com.iiitb.erp.repository.*;
import com.iiitb.erp.security.AuthenticatedUser;
import com.iiitb.erp.security.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin RBAC service for inspecting all faculty timetables/rosters and managing
 * schedules, faculty assignments, student enrollments, and OAuth user roles.
 */
@Service
public class AdminManagementService {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final StudentRepository studentRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final UserAccountRepository userAccountRepository;
    private final FacultyTimetableService facultyTimetableService;
    private final TimetableMapper mapper;

    public AdminManagementService(
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            FacultyCourseRepository facultyCourseRepository,
            CourseScheduleRepository courseScheduleRepository,
            SpecialisationCourseRepository specialisationCourseRepository,
            StudentRepository studentRepository,
            StudentCourseRepository studentCourseRepository,
            UserAccountRepository userAccountRepository,
            FacultyTimetableService facultyTimetableService,
            TimetableMapper mapper) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.specialisationCourseRepository = specialisationCourseRepository;
        this.studentRepository = studentRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.userAccountRepository = userAccountRepository;
        this.facultyTimetableService = facultyTimetableService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AdminOverviewDto getOverview() {
        List<Employee> employees = employeeRepository.findAllWithDepartment();
        List<Course> courses = courseRepository.findAllByOrderByCourseCodeAsc();
        List<Student> students = studentRepository.findAllWithDetails();
        List<UserAccount> users = userAccountRepository.findAllWithEmployee();

        List<Integer> courseIds = courses.stream().map(Course::getCourseId).toList();

        Map<Integer, List<FacultyCourse>> facultyByCourse = courseIds.isEmpty() ? Map.of() :
                facultyCourseRepository.findByCourseIdsWithEmployee(courseIds).stream()
                        .collect(Collectors.groupingBy(fc -> fc.getCourse().getCourseId()));

        Map<Integer, Long> courseCountByFaculty = new HashMap<>();
        for (List<FacultyCourse> list : facultyByCourse.values()) {
            for (FacultyCourse fc : list) {
                courseCountByFaculty.merge(fc.getEmployee().getEmployeeId(), 1L, Long::sum);
            }
        }

        Map<Integer, List<SpecialisationSummaryDto>> specsByCourse = courseIds.isEmpty() ? Map.of() :
                specialisationCourseRepository.findByCourseIdInWithSpecialisation(courseIds).stream()
                        .collect(Collectors.groupingBy(
                                sc -> sc.getCourse().getCourseId(),
                                Collectors.mapping(sc -> mapper.toSpecialisationSummary(sc.getSpecialisation()), Collectors.toList())
                        ));

        Map<Integer, List<ScheduleSlotDto>> schedulesByCourse = courseIds.isEmpty() ? Map.of() :
                courseScheduleRepository.findByCourseIdInWithCourse(courseIds).stream()
                        .sorted(Comparator
                                .comparingInt((CourseSchedule cs) -> TimeSlotUtils.daySortOrder(cs.getDay()))
                                .thenComparing(cs -> TimeSlotUtils.extractStartTimeOrMidnight(cs.getTime())))
                        .collect(Collectors.groupingBy(
                                cs -> cs.getCourse().getCourseId(),
                                Collectors.mapping(mapper::toScheduleSlot, Collectors.toList())
                        ));

        Map<Integer, Long> enrollmentCounts = new HashMap<>();
        if (!courseIds.isEmpty()) {
            for (Object[] row : studentCourseRepository.countEnrollmentsByCourseIds(courseIds)) {
                enrollmentCounts.put((Integer) row[0], ((Number) row[1]).longValue());
            }
        }

        List<AdminFacultyDto> facultyDtos = employees.stream()
                .map(e -> new AdminFacultyDto(
                        e.getEmployeeId(),
                        e.getFullName(),
                        e.getEmail(),
                        e.getTitle(),
                        e.getDepartment() != null ? e.getDepartment().getName() : null,
                        courseCountByFaculty.getOrDefault(e.getEmployeeId(), 0L).intValue()
                ))
                .toList();

        List<AdminCourseDto> courseDtos = courses.stream()
                .map(c -> {
                    List<FacultyCourse> assigned = facultyByCourse.getOrDefault(c.getCourseId(), List.of());
                    return new AdminCourseDto(
                            c.getCourseId(),
                            c.getCourseCode(),
                            c.getName(),
                            c.getYear(),
                            c.getTerm(),
                            c.getCredits(),
                            c.getCapacity(),
                            enrollmentCounts.getOrDefault(c.getCourseId(), 0L),
                            assigned.stream().map(fc -> fc.getEmployee().getFullName()).toList(),
                            assigned.stream().map(fc -> fc.getEmployee().getEmployeeId()).toList(),
                            specsByCourse.getOrDefault(c.getCourseId(), List.of()),
                            schedulesByCourse.getOrDefault(c.getCourseId(), List.of())
                    );
                })
                .toList();

        List<AdminStudentDto> studentDtos = students.stream()
                .map(s -> new AdminStudentDto(
                        s.getStudentId(),
                        s.getRollNumber(),
                        s.getFullName(),
                        s.getEmail(),
                        s.getDomain() != null ? s.getDomain().getProgram() : null,
                        s.getDomain() != null ? s.getDomain().getBatch() : null,
                        s.getSpecialisation() != null ? s.getSpecialisation().getCode() : null
                ))
                .toList();

        List<AdminUserDto> userDtos = users.stream()
                .map(u -> new AdminUserDto(
                        u.getUserId(),
                        u.getEmail(),
                        u.getFullName(),
                        u.getRole(),
                        u.isActive(),
                        u.getEmployee() != null ? u.getEmployee().getEmployeeId() : null,
                        u.getEmployee() != null ? u.getEmployee().getFullName() : null,
                        u.getLastLoginAt()
                ))
                .toList();

        long totalSchedules = courseScheduleRepository.count();
        return new AdminOverviewDto(
                facultyDtos.size(),
                courseDtos.size(),
                studentDtos.size(),
                totalSchedules,
                userDtos.size(),
                facultyDtos,
                courseDtos,
                studentDtos,
                userDtos
        );
    }

    @Transactional(readOnly = true)
    public FacultyTimetableResponse getFacultyTimetable(Integer employeeId) {
        if (employeeId == null || employeeId <= 0) {
            throw new BadRequestException("INVALID_EMPLOYEE_ID", "Employee ID must be a positive integer.");
        }
        Employee faculty = employeeRepository.findByIdWithDepartment(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FACULTY_NOT_FOUND", "Faculty with ID " + employeeId + " was not found."));
        return facultyTimetableService.buildTimetableForEmployee(faculty);
    }

    @Transactional(readOnly = true)
    public CourseStudentsResponse getCourseStudents(Integer courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BadRequestException("INVALID_COURSE_ID", "Course ID must be a positive integer.");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "COURSE_NOT_FOUND", "Course with ID " + courseId + " was not found."));
        return facultyTimetableService.buildCourseStudentsResponse(course);
    }

    @Transactional
    public ScheduleSlotDto addCourseSchedule(CreateScheduleRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "COURSE_NOT_FOUND", "Course with ID " + request.courseId() + " was not found."));

        String day = TimeSlotUtils.normalizeDay(request.day());
        TimeSlotUtils.TimeRange newRange = TimeSlotUtils.parseAndValidate(request.time());
        String room = request.room().trim();
        String building = request.building().trim();

        List<CourseSchedule> sameDaySchedules = courseScheduleRepository.findByDayIgnoreCaseWithCourse(day);

        // 1. Check physical room clash
        for (CourseSchedule existing : sameDaySchedules) {
            if (existing.getRoom().trim().equalsIgnoreCase(room)
                    && existing.getBuilding().trim().equalsIgnoreCase(building)) {
                TimeSlotUtils.TimeRange existingRange = TimeSlotUtils.parseAndValidate(existing.getTime());
                if (newRange.overlaps(existingRange)) {
                    throw new ConflictException(
                            "ROOM_TIME_CONFLICT",
                            String.format("Room %s (%s) is already booked on %s during %s for %s.",
                                    room, building, day, existing.getTime(), existing.getCourse().getCourseCode())
                    );
                }
            }
        }

        // 2. Check faculty timetable clash across all instructors assigned to this course
        List<FacultyCourse> courseInstructors = facultyCourseRepository.findByCourseIdWithEmployee(course.getCourseId());
        if (!courseInstructors.isEmpty()) {
            Set<Integer> instructorIds = courseInstructors.stream()
                    .map(fc -> fc.getEmployee().getEmployeeId())
                    .collect(Collectors.toSet());

            for (Integer instructorId : instructorIds) {
                Set<Integer> taughtCourseIds = facultyCourseRepository.findByEmployeeIdWithCourse(instructorId)
                        .stream()
                        .map(fc -> fc.getCourse().getCourseId())
                        .collect(Collectors.toSet());

                for (CourseSchedule existing : sameDaySchedules) {
                    if (taughtCourseIds.contains(existing.getCourse().getCourseId())) {
                        TimeSlotUtils.TimeRange existingRange = TimeSlotUtils.parseAndValidate(existing.getTime());
                        if (newRange.overlaps(existingRange)) {
                            throw new ConflictException(
                                    "FACULTY_TIME_CONFLICT",
                                    String.format("Assigned faculty already has %s scheduled on %s during %s.",
                                            existing.getCourse().getCourseCode(), day, existing.getTime())
                            );
                        }
                    }
                }
            }
        }

        CourseSchedule slot = new CourseSchedule();
        slot.setCourse(course);
        slot.setDay(day);
        slot.setTime(newRange.normalizedLabel());
        slot.setRoom(room);
        slot.setBuilding(building);

        CourseSchedule saved = courseScheduleRepository.save(slot);
        return mapper.toScheduleSlot(saved);
    }

    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        if (scheduleId == null || scheduleId <= 0) {
            throw new BadRequestException("INVALID_SCHEDULE_ID", "Schedule ID must be a positive integer.");
        }
        CourseSchedule existing = courseScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "SCHEDULE_NOT_FOUND", "Schedule slot with ID " + scheduleId + " was not found."));
        courseScheduleRepository.delete(existing);
    }

    @Transactional
    public void assignFacultyToCourse(AssignFacultyRequest request) {
        Employee employee = employeeRepository.findByIdWithDepartment(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FACULTY_NOT_FOUND", "Faculty with ID " + request.employeeId() + " was not found."));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "COURSE_NOT_FOUND", "Course with ID " + request.courseId() + " was not found."));

        if (facultyCourseRepository.existsByEmployeeEmployeeIdAndCourseCourseId(
                employee.getEmployeeId(), course.getCourseId())) {
            throw new ConflictException(
                    "ALREADY_ASSIGNED",
                    employee.getFullName() + " is already assigned to " + course.getCourseCode() + "."
            );
        }

        // Verify no schedule overlap between target course and faculty's existing courses
        List<CourseSchedule> targetSchedules = courseScheduleRepository.findByCourseCourseId(course.getCourseId());
        if (!targetSchedules.isEmpty()) {
            List<Integer> existingCourseIds = facultyCourseRepository.findByEmployeeIdWithCourse(employee.getEmployeeId())
                    .stream()
                    .map(fc -> fc.getCourse().getCourseId())
                    .toList();
            if (!existingCourseIds.isEmpty()) {
                List<CourseSchedule> existingSchedules =
                        courseScheduleRepository.findByCourseIdInWithCourse(existingCourseIds);
                for (CourseSchedule target : targetSchedules) {
                    TimeSlotUtils.TimeRange targetRange = TimeSlotUtils.parseAndValidate(target.getTime());
                    for (CourseSchedule existing : existingSchedules) {
                        if (target.getDay().equalsIgnoreCase(existing.getDay())) {
                            TimeSlotUtils.TimeRange existingRange = TimeSlotUtils.parseAndValidate(existing.getTime());
                            if (targetRange.overlaps(existingRange)) {
                                throw new ConflictException(
                                        "FACULTY_TIME_CONFLICT",
                                        String.format("%s already teaches %s on %s at %s.",
                                                employee.getFullName(), existing.getCourse().getCourseCode(),
                                                existing.getDay(), existing.getTime())
                                );
                            }
                        }
                    }
                }
            }
        }

        facultyCourseRepository.save(new FacultyCourse(employee, course));
    }

    @Transactional
    public void enrollStudent(EnrollStudentRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "STUDENT_NOT_FOUND", "Student with ID " + request.studentId() + " was not found."));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "COURSE_NOT_FOUND", "Course with ID " + request.courseId() + " was not found."));

        if (studentCourseRepository.existsByStudentStudentIdAndCourseCourseId(
                student.getStudentId(), course.getCourseId())) {
            throw new ConflictException(
                    "ALREADY_ENROLLED",
                    student.getRollNumber() + " is already enrolled in " + course.getCourseCode() + "."
            );
        }

        long currentCount = studentCourseRepository.countByCourseCourseId(course.getCourseId());
        if (currentCount >= course.getCapacity()) {
            throw new ConflictException(
                    "COURSE_CAPACITY_EXCEEDED",
                    "Course " + course.getCourseCode() + " has reached its maximum capacity of " + course.getCapacity() + "."
            );
        }

        String comment = request.comments() != null && !request.comments().isBlank()
                ? request.comments().trim()
                : "Enrolled by Academic Admin";
        studentCourseRepository.save(new StudentCourse(student, course, comment));
    }

    @Transactional
    public AdminUserDto createUserAccount(CreateUserAccountRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "User account already exists for " + email + ".");
        }

        Employee linkedEmployee = null;
        if (request.employeeId() != null) {
            linkedEmployee = employeeRepository.findByIdWithDepartment(request.employeeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "FACULTY_NOT_FOUND", "Employee with ID " + request.employeeId() + " was not found."));
            if (userAccountRepository.findByEmployeeEmployeeId(request.employeeId()).isPresent()) {
                throw new ConflictException(
                        "EMPLOYEE_ALREADY_LINKED",
                        "Employee " + linkedEmployee.getFullName() + " is already linked to another user account."
                );
            }
        } else if (request.role() == Role.FACULTY) {
            throw new BadRequestException(
                    "EMPLOYEE_ID_REQUIRED",
                    "FACULTY accounts must be linked to an existing Employee ID."
            );
        }

        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setActive(true);
        user.setEmployee(linkedEmployee);

        UserAccount saved = userAccountRepository.save(user);
        return new AdminUserDto(
                saved.getUserId(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRole(),
                saved.isActive(),
                linkedEmployee != null ? linkedEmployee.getEmployeeId() : null,
                linkedEmployee != null ? linkedEmployee.getFullName() : null,
                saved.getLastLoginAt()
        );
    }

    @Transactional
    public AdminUserDto updateUserRole(Integer userId, UpdateUserRoleRequest request, AuthenticatedUser actor) {
        if (userId == null || userId <= 0) {
            throw new BadRequestException("INVALID_USER_ID", "User ID must be a positive integer.");
        }
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "USER_NOT_FOUND", "User account with ID " + userId + " was not found."));

        if (actor != null && user.getUserId().equals(actor.userId())
                && (!Boolean.TRUE.equals(request.active()) || request.role() != Role.ADMIN)) {
            throw new BadRequestException(
                    "SELF_LOCKOUT_PREVENTED",
                    "You cannot deactivate your own Admin account or revoke your own ADMIN role."
            );
        }

        if (request.role() == Role.FACULTY && user.getEmployee() == null) {
            throw new BadRequestException(
                    "FACULTY_PROFILE_MISSING",
                    "Cannot assign FACULTY role to a user without a linked employee profile."
            );
        }

        user.setRole(request.role());
        user.setActive(request.active());
        UserAccount saved = userAccountRepository.save(user);

        Employee emp = saved.getEmployee();
        return new AdminUserDto(
                saved.getUserId(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRole(),
                saved.isActive(),
                emp != null ? emp.getEmployeeId() : null,
                emp != null ? emp.getFullName() : null,
                saved.getLastLoginAt()
        );
    }
}
