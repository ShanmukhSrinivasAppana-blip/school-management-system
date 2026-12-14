package com.school.service;

import com.school.dao.LeaveDAO;
import com.school.dao.LeaveDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.LeaveRequest;
import com.school.model.Role;
import com.school.util.DateUtil;
import com.school.util.Validator;

import java.sql.Date;
import java.util.List;

/**
 * Service managing leave applications, date overlap checks, and status workflow.
 */
public class LeaveService {

    private final LeaveDAO leaveDAO;

    public LeaveService() {
        this(new LeaveDAOImpl());
    }

    public LeaveService(LeaveDAO leaveDAO) {
        this.leaveDAO = leaveDAO;
    }

    /**
     * Submits a new leave application with validation and overlap check.
     */
    public Long applyLeave(String applicantType, Long applicantId, Date fromDate, Date toDate, String reason) {
        Validator.requireNonEmpty(applicantType, "Applicant Type");
        if (applicantId == null) {
            throw new ValidationException("Applicant identifier is required.");
        }
        Validator.validateDateRange(fromDate, toDate);
        Validator.requireNonEmpty(reason, "Reason for leave");

        // Overlapping approved leave check
        if (leaveDAO.hasOverlappingApprovedLeave(applicantType, applicantId, fromDate, toDate, null)) {
            throw new ValidationException("An approved leave request already exists overlapping with the requested date range (" +
                    DateUtil.formatDate(fromDate) + " to " + DateUtil.formatDate(toDate) + ").");
        }

        LeaveRequest req = new LeaveRequest(applicantType, applicantId, fromDate, toDate, reason.trim());
        return leaveDAO.save(req);
    }

    /**
     * Reviews a pending leave request (approve or reject) with reviewer remarks.
     */
    public void reviewLeave(Long leaveId, String status, String reviewedBy, String reviewRemarks) {
        if (leaveId == null) {
            throw new ValidationException("Leave ID is required.");
        }
        if (!"APPROVED".equalsIgnoreCase(status) && !"REJECTED".equalsIgnoreCase(status)) {
            throw new ValidationException("Invalid status: " + status + ". Must be APPROVED or REJECTED.");
        }
        Validator.requireNonEmpty(reviewedBy, "Reviewer username");

        LeaveRequest existing = leaveDAO.findById(leaveId)
                .orElseThrow(() -> new ValidationException("Leave request not found: " + leaveId));

        if ("APPROVED".equalsIgnoreCase(status)) {
            // Re-verify no overlap
            if (leaveDAO.hasOverlappingApprovedLeave(existing.getApplicantType(), existing.getApplicantId(),
                    existing.getFromDate(), existing.getToDate(), leaveId)) {
                throw new ValidationException("Cannot approve: an overlapping approved leave already exists for this applicant.");
            }
        }

        leaveDAO.updateStatus(leaveId, status.toUpperCase(), reviewedBy, reviewRemarks);
    }

    public List<LeaveRequest> getPendingLeavesForReview(Role role) {
        if (role == Role.ADMIN) {
            return leaveDAO.findPendingLeaves();
        } else if (role == Role.TEACHER) {
            // Teachers only review student leaves
            return leaveDAO.findPendingLeavesByApplicantType("STUDENT");
        }
        return List.of();
    }

    public List<LeaveRequest> getApplicantHistory(String applicantType, Long applicantId) {
        return leaveDAO.findByApplicant(applicantType, applicantId);
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveDAO.findAll();
    }

    public long getTotalApprovedDays(String applicantType, Long applicantId) {
        return leaveDAO.getTotalApprovedDays(applicantType, applicantId);
    }
}
