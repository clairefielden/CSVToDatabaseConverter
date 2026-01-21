package com.velos.repository;

import com.velos.models.DegreeLevel;
import com.velos.models.Students;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * This repo already provides saveAll() and findById()
 */
public interface StudentsRepository extends JpaRepository<Students, Long> {
    // Find all students by degree level
    List<Students> findByDegreeLevel(DegreeLevel degreeLevel);

    // Find students by last name
    List<Students> findByLastNameIgnoreCase(String lastName);

    // Find students older than a given age
    List<Students> findByAgeGreaterThan(Integer age);
}