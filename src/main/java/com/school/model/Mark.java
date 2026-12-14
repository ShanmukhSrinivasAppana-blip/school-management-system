package com.school.model;

import java.math.BigDecimal;

/**
 * Model representing marks obtained by a student in a specific exam and subject.
 */
public class Mark {
    private Long id;
    private Long studentId;
    private Long examId;
    private Long subjectId;
    private BigDecimal marksObtained;

    // Transient fields for convenient UI binding and reports
    private String studentName;
    private String rollNo;
    private String subjectName;
    private String examName;
    private Integer maxMarks;

    public Mark() {}

    public Mark(Long studentId, Long examId, Long subjectId, BigDecimal marksObtained) {
        this.studentId = studentId;
        this.examId = examId;
        this.subjectId = subjectId;
        this.marksObtained = marksObtained;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public BigDecimal getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(BigDecimal marksObtained) {
        this.marksObtained = marksObtained;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Integer maxMarks) {
        this.maxMarks = maxMarks;
    }
}
