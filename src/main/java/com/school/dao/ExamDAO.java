package com.school.dao;

import com.school.model.Exam;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Exam entities.
 */
public interface ExamDAO {
    Optional<Exam> findById(Long id);
    List<Exam> findByClassName(String className);
    List<Exam> findAll();
    Long save(Exam exam);
}
