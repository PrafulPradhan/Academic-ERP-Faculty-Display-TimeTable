package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Employee;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE LOWER(e.email) = LOWER(:email)")
    Optional<Employee> findByEmailIgnoreCaseWithDepartment(String email);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.employeeId = :employeeId")
    Optional<Employee> findByIdWithDepartment(Integer employeeId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department ORDER BY e.employeeId ASC")
    List<Employee> findAllWithDepartment();
}
