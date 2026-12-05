package com.iiitb.erp.repository;

import com.iiitb.erp.entity.SpecialisationCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface SpecialisationCourseRepository extends JpaRepository<SpecialisationCourse, Integer> {

    @Query("""
           SELECT sc FROM SpecialisationCourse sc
           JOIN FETCH sc.specialisation s
           WHERE sc.course.courseId IN :courseIds
           ORDER BY s.code ASC
           """)
    List<SpecialisationCourse> findByCourseIdInWithSpecialisation(Collection<Integer> courseIds);

    @Query("""
           SELECT sc FROM SpecialisationCourse sc
           JOIN FETCH sc.specialisation s
           WHERE sc.course.courseId = :courseId
           ORDER BY s.code ASC
           """)
    List<SpecialisationCourse> findByCourseIdWithSpecialisation(Integer courseId);

    boolean existsBySpecialisationSpecialisationIdAndCourseCourseId(Integer specialisationId, Integer courseId);
}
