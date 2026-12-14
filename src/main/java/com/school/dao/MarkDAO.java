package com.school.dao;

import com.school.model.Mark;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Marks and Examination Scores.
 */
public interface MarkDAO {
    Optional<Mark> findByStudentExamSubject(Long studentId, Long examId, Long subjectId);
    List<Mark> findByStudentAndExam(Long studentId, Long examId);
    List<Mark> findByExamAndSubject(Long examId, Long subjectId);
    void saveOrUpdateBatch(List<Mark> marks);
}
