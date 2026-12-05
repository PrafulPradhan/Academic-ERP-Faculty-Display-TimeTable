package com.iiitb.erp.repository;

import com.iiitb.erp.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Integer> {

    @Query("""
           SELECT cs FROM CourseSchedule cs
           JOIN FETCH cs.course c
           WHERE c.courseId IN :courseIds
           """)
    List<CourseSchedule> findByCourseIdInWithCourse(Collection<Integer> courseIds);

    List<CourseSchedule> findByCourseCourseId(Integer courseId);

    @Query("""
           SELECT cs FROM CourseSchedule cs
           JOIN FETCH cs.course c
           WHERE UPPER(cs.day) = UPPER(:day)
           """)
    List<CourseSchedule> findByDayIgnoreCaseWithCourse(String day);
}
