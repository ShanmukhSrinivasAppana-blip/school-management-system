package com.school.dao;

import com.school.model.Faculty;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Faculty entities.
 */
public interface FacultyDAO {
    Optional<Faculty> findById(Long id);
    Optional<Faculty> findByEmpCode(String empCode);
    List<Faculty> findAll();
    List<Faculty> search(String query);
    Long save(Faculty faculty);
    void update(Faculty faculty);
    void delete(Long id);
    int countAll();
}
