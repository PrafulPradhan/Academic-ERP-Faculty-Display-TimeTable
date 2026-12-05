package com.iiitb.erp.repository;

import com.iiitb.erp.entity.FacultyCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Integer> {

    @Query("""
           SELECT fc FROM FacultyCourse fc
           JOIN FETCH fc.course c
           WHERE fc.employee.employeeId = :employeeId
           ORDER BY c.courseCode ASC
           """)
    List<FacultyCourse> findByEmployeeIdWithCourse(Integer employeeId);

    boolean existsByEmployeeEmployeeIdAndCourseCourseId(Integer employeeId, Integer courseId);

    @Query("""
           SELECT fc FROM FacultyCourse fc
           JOIN FETCH fc.employee e
           WHERE fc.course.courseId IN :courseIds
           """)
    List<FacultyCourse> findByCourseIdsWithEmployee(Collection<Integer> courseIds);

    @Query("""
           SELECT fc FROM FacultyCourse fc
           JOIN FETCH fc.employee e
           WHERE fc.course.courseId = :courseId
           """)
    List<FacultyCourse> findByCourseIdWithEmployee(Integer courseId);
}
