package com.school.dao;

import com.school.model.FeePayment;
import com.school.model.FeeStructure;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Fee Structure and Payments.
 */
public interface FeeDAO {
    List<FeeStructure> getFeeStructuresByClass(String className);
    List<FeeStructure> getAllFeeStructures();
    Long saveFeeStructure(FeeStructure structure);
    void deleteFeeStructure(Long id);

    List<FeePayment> getPaymentsByStudent(Long studentId);
    List<FeePayment> getAllPayments();
    Optional<FeePayment> getPaymentById(Long id);
    Optional<FeePayment> getPaymentByReceiptNo(String receiptNo);

    String recordPayment(FeePayment payment);
    String generateNextReceiptNo();
    BigDecimal getTotalCollectedThisMonth();
    BigDecimal getPendingDues(Long studentId, String className);
}
