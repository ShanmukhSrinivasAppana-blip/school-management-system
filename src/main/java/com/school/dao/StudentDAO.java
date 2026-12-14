package com.school.dao;

import com.school.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Student entities.
 */
public interface StudentDAO {
    Optional<Student> findById(Long id);
    Optional<Student> findByRollNo(String rollNo);
    List<Student> findAll();
    List<Student> findByClass(String className);
    List<Student> search(String query);
    List<String> getAllClasses();
    Long save(Student student);
    void update(Student student);
    void delete(Long id);
    int countAll();
}
