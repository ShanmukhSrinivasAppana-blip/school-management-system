package com.school.dao;

import com.school.model.LeaveRequest;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Leave Requests and Workflow.
 */
public interface LeaveDAO {
    Optional<LeaveRequest> findById(Long id);
    List<LeaveRequest> findByApplicant(String applicantType, Long applicantId);
    List<LeaveRequest> findPendingLeaves();
    List<LeaveRequest> findPendingLeavesByApplicantType(String applicantType);
    List<LeaveRequest> findAll();

    Long save(LeaveRequest request);
    void updateStatus(Long id, String status, String reviewedBy, String reviewRemarks);
    boolean hasOverlappingApprovedLeave(String applicantType, Long applicantId, Date fromDate, Date toDate, Long excludeId);
    int countPendingLeaves();
    long getTotalApprovedDays(String applicantType, Long applicantId);
}
