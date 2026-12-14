package com.school.service;

import com.school.dao.FeeDAO;
import com.school.dao.FeeDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.FeePayment;
import com.school.model.FeeStructure;
import com.school.model.Student;
import com.school.util.Validator;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * Service managing fee operations, payment recording, and receipt generation.
 */
public class FeeService {

    private final FeeDAO feeDAO;
    private final StudentDAO studentDAO;

    public FeeService() {
        this(new FeeDAOImpl(), new StudentDAOImpl());
    }

    public FeeService(FeeDAO feeDAO, StudentDAO studentDAO) {
        this.feeDAO = feeDAO;
        this.studentDAO = studentDAO;
    }

    public FeePayment processPayment(Long studentId, Long feeStructureId, BigDecimal amountPaid,
                                     Date paymentDate, String paymentMode, String remarks) {
        if (studentId == null) {
            throw new ValidationException("Please select a valid student.");
        }
        if (feeStructureId == null) {
            throw new ValidationException("Please select a fee structure component.");
        }
        Validator.validatePositiveAmount(amountPaid, "Payment amount");
        Validator.requireNonEmpty(paymentMode, "Payment mode");

        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new ValidationException("Student not found: " + studentId));

        FeePayment payment = new FeePayment();
        payment.setStudentId(studentId);
        payment.setFeeStructureId(feeStructureId);
        payment.setAmountPaid(amountPaid);
        payment.setPaymentDate(paymentDate != null ? paymentDate : new Date(System.currentTimeMillis()));
        payment.setPaymentMode(paymentMode);
        payment.setRemarks(remarks);

        String receiptNo = feeDAO.recordPayment(payment);
        return feeDAO.getPaymentByReceiptNo(receiptNo).orElse(payment);
    }

    public List<FeePayment> getPaymentsForStudent(Long studentId) {
        return feeDAO.getPaymentsByStudent(studentId);
    }

    public List<FeePayment> getAllPayments() {
        return feeDAO.getAllPayments();
    }

    public BigDecimal getPendingDues(Long studentId, String className) {
        return feeDAO.getPendingDues(studentId, className);
    }

    public List<FeeStructure> getFeeStructuresForClass(String className) {
        return feeDAO.getFeeStructuresByClass(className);
    }

    public List<FeeStructure> getAllFeeStructures() {
        return feeDAO.getAllFeeStructures();
    }

    public Long saveFeeStructure(FeeStructure structure) {
        Validator.requireNonEmpty(structure.getClassName(), "Class Name");
        Validator.requireNonEmpty(structure.getFeeType(), "Fee Type");
        Validator.validatePositiveAmount(structure.getAmount(), "Fee Amount");
        if (structure.getDueDate() == null) {
            throw new ValidationException("Due Date is required.");
        }
        return feeDAO.saveFeeStructure(structure);
    }
}
