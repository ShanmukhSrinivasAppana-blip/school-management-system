package com.school.service;

import com.school.dao.ExamDAO;
import com.school.dao.ExamDAOImpl;
import com.school.dao.MarkDAO;
import com.school.dao.MarkDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Exam;
import com.school.model.Mark;
import com.school.model.ReportCard;
import com.school.model.Student;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Service for computing academic report cards, grading scales, and class rankings.
 */
public class ReportCardService {

    private final StudentDAO studentDAO;
    private final ExamDAO examDAO;
    private final MarkDAO markDAO;

    public ReportCardService() {
        this(new StudentDAOImpl(), new ExamDAOImpl(), new MarkDAOImpl());
    }

    public ReportCardService(StudentDAO studentDAO, ExamDAO examDAO, MarkDAO markDAO) {
        this.studentDAO = studentDAO;
        this.examDAO = examDAO;
        this.markDAO = markDAO;
    }

    /**
     * Compiles a comprehensive Report Card for a student in a specific exam.
     */
    public ReportCard generateReportCard(Long studentId, Long examId) {
        if (studentId == null || examId == null) {
            throw new ValidationException("Student ID and Exam ID are required to generate report card.");
        }

        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new ValidationException("Student not found with ID: " + studentId));
        Exam exam = examDAO.findById(examId)
                .orElseThrow(() -> new ValidationException("Exam not found with ID: " + examId));

        List<Mark> marks = markDAO.findByStudentAndExam(studentId, examId);
        if (marks.isEmpty()) {
            throw new ValidationException("No examination marks recorded for " + student.getName() + " in " + exam.getName());
        }

        ReportCard reportCard = new ReportCard();
        reportCard.setStudent(student);
        reportCard.setExam(exam);

        BigDecimal totalObtained = BigDecimal.ZERO;
        BigDecimal totalMax = BigDecimal.ZERO;
        boolean hasFailedSubject = false;

        for (Mark m : marks) {
            BigDecimal maxMarks = BigDecimal.valueOf(m.getMaxMarks() != null ? m.getMaxMarks() : exam.getMaxMarks());
            BigDecimal obtained = m.getMarksObtained() != null ? m.getMarksObtained() : BigDecimal.ZERO;

            totalObtained = totalObtained.add(obtained);
            totalMax = totalMax.add(maxMarks);

            double percentage = maxMarks.compareTo(BigDecimal.ZERO) > 0 ?
                    obtained.divide(maxMarks, 4, RoundingMode.HALF_UP).doubleValue() * 100.0 : 0.0;

            String grade = calculateGrade(percentage);
            String remarks = getRemarksForGrade(grade);

            if (percentage < 40.0) {
                hasFailedSubject = true;
            }

            ReportCard.SubjectScore score = new ReportCard.SubjectScore(
                    m.getSubjectName() != null ? m.getSubjectName() : "Subject #" + m.getSubjectId(),
                    maxMarks,
                    obtained,
                    percentage,
                    grade,
                    remarks
            );
            reportCard.addSubjectScore(score);
        }

        reportCard.setTotalMarksObtained(totalObtained);
        reportCard.setTotalMaxMarks(totalMax);

        double overallPct = totalMax.compareTo(BigDecimal.ZERO) > 0 ?
                totalObtained.divide(totalMax, 4, RoundingMode.HALF_UP).doubleValue() * 100.0 : 0.0;
        reportCard.setOverallPercentage(overallPct);

        String overallGrade = calculateGrade(overallPct);
        reportCard.setOverallGrade(overallGrade);

        reportCard.setOverallResult(!hasFailedSubject && overallPct >= 40.0 ? "PASS" : "FAIL");

        // Compute class ranking
        calculateClassRank(reportCard, student, exam);

        return reportCard;
    }

    /**
     * Configurable grading scale.
     */
    public String calculateGrade(double percentage) {
        if (percentage >= 90.0) return "A+";
        if (percentage >= 80.0) return "A";
        if (percentage >= 70.0) return "B";
        if (percentage >= 60.0) return "C";
        if (percentage >= 50.0) return "D";
        return "F";
    }

    public String getRemarksForGrade(String grade) {
        return switch (grade) {
            case "A+" -> "Outstanding Performance";
            case "A" -> "Excellent";
            case "B" -> "Very Good";
            case "C" -> "Good";
            case "D" -> "Satisfactory";
            default -> "Needs Substantial Improvement";
        };
    }

    private void calculateClassRank(ReportCard reportCard, Student student, Exam exam) {
        List<Student> classmates = studentDAO.findByClass(student.getClassName());
        if (classmates.isEmpty()) {
            reportCard.setClassRank(1);
            reportCard.setTotalStudentsInClass(1);
            return;
        }

        List<StudentScoreSummary> summaries = new ArrayList<>();
        for (Student s : classmates) {
            List<Mark> sMarks = markDAO.findByStudentAndExam(s.getId(), exam.getId());
            BigDecimal sum = BigDecimal.ZERO;
            for (Mark m : sMarks) {
                if (m.getMarksObtained() != null) {
                    sum = sum.add(m.getMarksObtained());
                }
            }
            summaries.add(new StudentScoreSummary(s.getId(), sum));
        }

        // Sort descending by total score
        summaries.sort(Comparator.comparing(StudentScoreSummary::getTotalMarks).reversed());

        int rank = 1;
        for (int i = 0; i < summaries.size(); i++) {
            if (summaries.get(i).studentId.equals(student.getId())) {
                rank = i + 1;
                break;
            }
        }

        reportCard.setClassRank(rank);
        reportCard.setTotalStudentsInClass(summaries.size());
    }

    private static class StudentScoreSummary {
        final Long studentId;
        final BigDecimal totalMarks;

        StudentScoreSummary(Long studentId, BigDecimal totalMarks) {
            this.studentId = studentId;
            this.totalMarks = totalMarks;
        }

        BigDecimal getTotalMarks() {
            return totalMarks;
        }
    }
}
