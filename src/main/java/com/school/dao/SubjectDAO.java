package com.school.dao;

import com.school.model.Subject;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Subject entities.
 */
public interface SubjectDAO {
    Optional<Subject> findById(Long id);
    List<Subject> findByClassName(String className);
    List<Subject> findAll();
    Long save(Subject subject);
}
