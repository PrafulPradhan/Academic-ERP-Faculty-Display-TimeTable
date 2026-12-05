package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    @Query("""
           SELECT s FROM Student s
           JOIN FETCH s.domain
           LEFT JOIN FETCH s.specialisation
           ORDER BY s.rollNumber ASC
           """)
    List<Student> findAllWithDetails();
}
