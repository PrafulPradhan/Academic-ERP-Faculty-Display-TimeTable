package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialisationRepository extends JpaRepository<Specialisation, Integer> {
    List<Specialisation> findAllByOrderByCodeAsc();
}
