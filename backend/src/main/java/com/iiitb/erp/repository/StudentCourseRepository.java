package com.iiitb.erp.repository;

import com.iiitb.erp.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Integer> {

    @Query("""
           SELECT sc FROM StudentCourse sc
           JOIN FETCH sc.student s
           JOIN FETCH s.domain d
           LEFT JOIN FETCH s.specialisation sp
           WHERE sc.course.courseId = :courseId
           ORDER BY s.rollNumber ASC
           """)
    List<StudentCourse> findByCourseIdWithStudentDetails(Integer courseId);

    long countByCourseCourseId(Integer courseId);

    boolean existsByStudentStudentIdAndCourseCourseId(Integer studentId, Integer courseId);

    Optional<StudentCourse> findByStudentStudentIdAndCourseCourseId(Integer studentId, Integer courseId);

    @Query("""
           SELECT sc.course.courseId, COUNT(sc.id)
           FROM StudentCourse sc
           WHERE sc.course.courseId IN :courseIds
           GROUP BY sc.course.courseId
           """)
    List<Object[]> countEnrollmentsByCourseIds(Collection<Integer> courseIds);
}
