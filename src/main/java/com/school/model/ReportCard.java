package com.school.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a compiled Report Card for a student in a specific exam.
 */
public class ReportCard {
    private Student student;
    private Exam exam;
    private List<SubjectScore> subjectScores;
    private BigDecimal totalMarksObtained;
    private BigDecimal totalMaxMarks;
    private double overallPercentage;
    private String overallGrade;
    private String overallResult; // PASS or FAIL
    private int classRank;
    private int totalStudentsInClass;

    public static class SubjectScore {
        private String subjectName;
        private BigDecimal maxMarks;
        private BigDecimal marksObtained;
        private double percentage;
        private String grade;
        private String remarks;

        public SubjectScore() {}

        public SubjectScore(String subjectName, BigDecimal maxMarks, BigDecimal marksObtained,
                            double percentage, String grade, String remarks) {
            this.subjectName = subjectName;
            this.maxMarks = maxMarks;
            this.marksObtained = marksObtained;
            this.percentage = percentage;
            this.grade = grade;
            this.remarks = remarks;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
        }

        public BigDecimal getMaxMarks() {
            return maxMarks;
        }

        public void setMaxMarks(BigDecimal maxMarks) {
            this.maxMarks = maxMarks;
        }

        public BigDecimal getMarksObtained() {
            return marksObtained;
        }

        public void setMarksObtained(BigDecimal marksObtained) {
            this.marksObtained = marksObtained;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }

    public ReportCard() {
        this.subjectScores = new ArrayList<>();
        this.totalMarksObtained = BigDecimal.ZERO;
        this.totalMaxMarks = BigDecimal.ZERO;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public List<SubjectScore> getSubjectScores() {
        return subjectScores;
    }

    public void setSubjectScores(List<SubjectScore> subjectScores) {
        this.subjectScores = subjectScores;
    }

    public void addSubjectScore(SubjectScore score) {
        this.subjectScores.add(score);
    }

    public BigDecimal getTotalMarksObtained() {
        return totalMarksObtained;
    }

    public void setTotalMarksObtained(BigDecimal totalMarksObtained) {
        this.totalMarksObtained = totalMarksObtained;
    }

    public BigDecimal getTotalMaxMarks() {
        return totalMaxMarks;
    }

    public void setTotalMaxMarks(BigDecimal totalMaxMarks) {
        this.totalMaxMarks = totalMaxMarks;
    }

    public double getOverallPercentage() {
        return overallPercentage;
    }

    public void setOverallPercentage(double overallPercentage) {
        this.overallPercentage = overallPercentage;
    }

    public String getOverallGrade() {
        return overallGrade;
    }

    public void setOverallGrade(String overallGrade) {
        this.overallGrade = overallGrade;
    }

    public String getOverallResult() {
        return overallResult;
    }

    public void setOverallResult(String overallResult) {
        this.overallResult = overallResult;
    }

    public int getClassRank() {
        return classRank;
    }

    public void setClassRank(int classRank) {
        this.classRank = classRank;
    }

    public int getTotalStudentsInClass() {
        return totalStudentsInClass;
    }

    public void setTotalStudentsInClass(int totalStudentsInClass) {
        this.totalStudentsInClass = totalStudentsInClass;
    }
}
