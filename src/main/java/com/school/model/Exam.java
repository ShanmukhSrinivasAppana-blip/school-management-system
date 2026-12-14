package com.school.model;

import java.sql.Date;

/**
 * Model representing an Examination.
 */
public class Exam {
    private Long id;
    private String name;
    private String className;
    private Date examDate;
    private int maxMarks;

    public Exam() {
        this.maxMarks = 100;
    }

    public Exam(Long id, String name, String className, Date examDate, int maxMarks) {
        this.id = id;
        this.name = name;
        this.className = className;
        this.examDate = examDate;
        this.maxMarks = maxMarks;
    }

    public Exam(String name, String className, Date examDate, int maxMarks) {
        this.name = name;
        this.className = className;
        this.examDate = examDate;
        this.maxMarks = maxMarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Date getExamDate() {
        return examDate;
    }

    public void setExamDate(Date examDate) {
        this.examDate = examDate;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(int maxMarks) {
        this.maxMarks = maxMarks;
    }

    @Override
    public String toString() {
        return name + " (" + className + ")";
    }
}
