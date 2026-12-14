package com.school.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model representing a Leave application submitted by a Student or Faculty member.
 */
public class LeaveRequest {
    private Long id;
    private String applicantType; // STUDENT, FACULTY
    private Long applicantId;
    private Date fromDate;
    private Date toDate;
    private String reason;
    private String status; // PENDING, APPROVED, REJECTED
    private String reviewedBy;
    private Timestamp appliedOn;
    private String reviewRemarks;

    // Transient fields for display
    private String applicantName;
    private String applicantCode; // Roll No or Emp Code
    private String applicantDetails; // Class & Section or Department

    public LeaveRequest() {
        this.status = "PENDING";
    }

    public LeaveRequest(String applicantType, Long applicantId, Date fromDate,
                        Date toDate, String reason) {
        this.applicantType = applicantType;
        this.applicantId = applicantId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = "PENDING";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApplicantType() {
        return applicantType;
    }

    public void setApplicantType(String applicantType) {
        this.applicantType = applicantType;
    }

    public Long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Long applicantId) {
        this.applicantId = applicantId;
    }

    public Date getFromDate() {
        return fromDate;
    }

    public void setFromDate(Date fromDate) {
        this.fromDate = fromDate;
    }

    public Date getToDate() {
        return toDate;
    }

    public void setToDate(Date toDate) {
        this.toDate = toDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Timestamp getAppliedOn() {
        return appliedOn;
    }

    public void setAppliedOn(Timestamp appliedOn) {
        this.appliedOn = appliedOn;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getApplicantCode() {
        return applicantCode;
    }

    public void setApplicantCode(String applicantCode) {
        this.applicantCode = applicantCode;
    }

    public String getApplicantDetails() {
        return applicantDetails;
    }

    public void setApplicantDetails(String applicantDetails) {
        this.applicantDetails = applicantDetails;
    }
}
