package com.iiitb.erp.repository;

import com.iiitb.erp.entity.UserAccount;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Integer> {

    @Query("""
           SELECT u FROM UserAccount u
           LEFT JOIN FETCH u.employee e
           LEFT JOIN FETCH e.department
           WHERE LOWER(u.email) = LOWER(:email)
           """)
    Optional<UserAccount> findByEmailIgnoreCaseWithEmployee(String email);

    @Query("""
           SELECT u FROM UserAccount u
           LEFT JOIN FETCH u.employee e
           LEFT JOIN FETCH e.department
           ORDER BY u.userId ASC
           """)
    List<UserAccount> findAllWithEmployee();

    boolean existsByEmailIgnoreCase(String email);

    Optional<UserAccount> findByEmployeeEmployeeId(Integer employeeId);
}
