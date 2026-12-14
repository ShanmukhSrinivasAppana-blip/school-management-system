package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.dao.ExamDAO;
import com.school.dao.ExamDAOImpl;
import com.school.dao.FacultyDAO;
import com.school.dao.FacultyDAOImpl;
import com.school.dao.FeeDAO;
import com.school.dao.FeeDAOImpl;
import com.school.dao.LeaveDAO;
import com.school.dao.LeaveDAOImpl;
import com.school.dao.MarkDAO;
import com.school.dao.MarkDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.dao.SubjectDAO;
import com.school.dao.SubjectDAOImpl;
import com.school.dao.UserDAO;
import com.school.dao.UserDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Faculty;
import com.school.model.FeePayment;
import com.school.model.LeaveRequest;
import com.school.model.Mark;
import com.school.model.Student;
import com.school.model.User;
import com.school.util.DateUtil;
import com.school.util.PasswordUtil;
import com.school.util.Validator;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Phase 2 Verification Test: DAO layer, exceptions, and utilities.
 */
public class Phase2Test {

    public static void main(String[] args) {
        System.out.println("=== Starting Phase 2 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        // 1. Test UserDAO
        UserDAO userDAO = new UserDAOImpl();
        Optional<User> adminOpt = userDAO.findByUsername("admin");
        if (adminOpt.isEmpty()) throw new AssertionError("Admin user not found in UserDAO");
        User admin = adminOpt.get();
        if (!PasswordUtil.verifyPassword("Admin@123", admin.getSalt(), admin.getPasswordHash())) {
            throw new AssertionError("Admin password verification failed");
        }
        System.out.println("[PASS] UserDAO: admin authenticated successfully");

        // 2. Test StudentDAO
        StudentDAO studentDAO = new StudentDAOImpl();
        int totalStudents = studentDAO.countAll();
        if (totalStudents < 10) throw new AssertionError("Expected at least 10 students, got: " + totalStudents);
        List<Student> class10Students = studentDAO.findByClass("Class 10");
        if (class10Students.isEmpty()) throw new AssertionError("No students found in Class 10");
        List<Student> searchResult = studentDAO.search("Alice");
        if (searchResult.isEmpty()) throw new AssertionError("Search for 'Alice' returned no results");
        System.out.println("[PASS] StudentDAO: count=" + totalStudents + ", class10=" + class10Students.size() + ", search='Alice' OK");

        // 3. Test FacultyDAO
        FacultyDAO facultyDAO = new FacultyDAOImpl();
        int totalFaculty = facultyDAO.countAll();
        if (totalFaculty < 3) throw new AssertionError("Expected at least 3 faculty, got: " + totalFaculty);
        Optional<Faculty> fOpt = facultyDAO.findByEmpCode("EMP001");
        if (fOpt.isEmpty()) throw new AssertionError("Faculty EMP001 not found");
        System.out.println("[PASS] FacultyDAO: count=" + totalFaculty + ", EMP001=" + fOpt.get().getName());

        // 4. Test SubjectDAO & ExamDAO
        SubjectDAO subjectDAO = new SubjectDAOImpl();
        ExamDAO examDAO = new ExamDAOImpl();
        if (subjectDAO.findByClassName("Class 10").size() < 5) throw new AssertionError("Class 10 subjects missing");
        if (examDAO.findAll().isEmpty()) throw new AssertionError("Exams missing");
        System.out.println("[PASS] SubjectDAO & ExamDAO verified");

        // 5. Test MarkDAO with transactional batch save
        MarkDAO markDAO = new MarkDAOImpl();
        List<Mark> aliceMarks = markDAO.findByStudentAndExam(1L, 1L);
        if (aliceMarks.isEmpty()) throw new AssertionError("Alice marks not found");
        // Test updating marks via batch
        aliceMarks.get(0).setMarksObtained(new BigDecimal("99.50"));
        markDAO.saveOrUpdateBatch(aliceMarks);
        Optional<Mark> updatedMark = markDAO.findByStudentExamSubject(1L, 1L, aliceMarks.get(0).getSubjectId());
        if (updatedMark.isEmpty() || updatedMark.get().getMarksObtained().compareTo(new BigDecimal("99.50")) != 0) {
            throw new AssertionError("Batch mark update failed to persist");
        }
        System.out.println("[PASS] MarkDAO: batch transactional update verified (Alice mark updated to 99.50)");

        // 6. Test FeeDAO
        FeeDAO feeDAO = new FeeDAOImpl();
        BigDecimal monthlyFees = feeDAO.getTotalCollectedThisMonth();
        System.out.println("Fees collected this month: $" + monthlyFees);
        String nextReceipt = feeDAO.generateNextReceiptNo();
        System.out.println("Generated next receipt number: " + nextReceipt);
        FeePayment payment = new FeePayment();
        payment.setStudentId(1L);
        payment.setFeeStructureId(3L);
        payment.setAmountPaid(new BigDecimal("3000.00"));
        payment.setPaymentDate(DateUtil.today());
        payment.setPaymentMode("ONLINE");
        payment.setRemarks("Sports activity fee payment");
        String issuedReceipt = feeDAO.recordPayment(payment);
        if (issuedReceipt == null || !issuedReceipt.startsWith("RCP-")) {
            throw new AssertionError("Invalid receipt generated: " + issuedReceipt);
        }
        System.out.println("[PASS] FeeDAO: recorded payment with receipt: " + issuedReceipt);

        // 7. Test LeaveDAO
        LeaveDAO leaveDAO = new LeaveDAOImpl();
        int pendingCount = leaveDAO.countPendingLeaves();
        System.out.println("Pending leaves: " + pendingCount);
        LeaveRequest newLeave = new LeaveRequest("STUDENT", 4L, Date.valueOf("2026-11-10"), Date.valueOf("2026-11-12"), "Medical checkup");
        Long leaveId = leaveDAO.save(newLeave);
        if (leaveId == null) throw new AssertionError("Failed to save leave request");
        leaveDAO.updateStatus(leaveId, "APPROVED", "teacher1", "Approved medical leave");
        boolean hasOverlap = leaveDAO.hasOverlappingApprovedLeave("STUDENT", 4L, Date.valueOf("2026-11-11"), Date.valueOf("2026-11-15"), null);
        if (!hasOverlap) throw new AssertionError("Overlap detection failed");
        long approvedDays = leaveDAO.getTotalApprovedDays("STUDENT", 4L);
        if (approvedDays < 3) throw new AssertionError("Expected at least 3 approved days for applicant 4, got: " + approvedDays);
        System.out.println("[PASS] LeaveDAO: leave applied, approved, overlap detected, total approved days=" + approvedDays);

        // 8. Test Validator
        Validator.validateEmail("john.doe@example.com");
        Validator.validatePhone("9876543210");
        Validator.validateRollNo("R1001");
        Validator.validateMark(new BigDecimal("85.5"), 100);
        try {
            Validator.validateEmail("invalid-email");
            throw new AssertionError("Validation should have failed for invalid email");
        } catch (ValidationException e) {
            // Expected
        }
        System.out.println("[PASS] Validator: all assertions passed");

        System.out.println("=== Phase 2 Verification Complete: All Checks Passed! ===");
    }
}
