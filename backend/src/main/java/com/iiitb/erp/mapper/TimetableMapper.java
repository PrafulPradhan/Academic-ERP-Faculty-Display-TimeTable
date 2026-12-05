package com.iiitb.erp.mapper;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.entity.*;
import org.springframework.stereotype.Component;

/**
 * Pure mapper converting JPA entities into API response DTOs.
 */
@Component
public class TimetableMapper {

    public UserProfileResponse toUserProfile(UserAccount user) {
        Employee emp = user.getEmployee();
        return new UserProfileResponse(
                user.getUserId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                emp != null ? emp.getEmployeeId() : null,
                emp != null ? emp.getTitle() : null,
                emp != null && emp.getDepartment() != null ? emp.getDepartment().getName() : null
        );
    }

    public SpecialisationSummaryDto toSpecialisationSummary(Specialisation spec) {
        return new SpecialisationSummaryDto(
                spec.getSpecialisationId(),
                spec.getCode(),
                spec.getName()
        );
    }

    public ScheduleSlotDto toScheduleSlot(CourseSchedule cs) {
        return new ScheduleSlotDto(
                cs.getId(),
                cs.getDay(),
                cs.getTime(),
                cs.getRoom(),
                cs.getBuilding()
        );
    }

    public EnrolledStudentDto toEnrolledStudent(StudentCourse sc) {
        Student s = sc.getStudent();
        Domain d = s.getDomain();
        Specialisation sp = s.getSpecialisation();
        return new EnrolledStudentDto(
                s.getStudentId(),
                s.getRollNumber(),
                s.getFullName(),
                s.getEmail(),
                s.getCgpa(),
                s.getTotalCredits(),
                s.getGraduationYear(),
                d != null ? d.getProgram() : null,
                d != null ? d.getBatch() : null,
                sp != null ? sp.getCode() : null,
                sp != null ? sp.getName() : null,
                sc.getComments()
        );
    }
}
