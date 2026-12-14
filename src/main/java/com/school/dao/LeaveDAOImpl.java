package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.LeaveRequest;
import com.school.util.DateUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of LeaveDAO.
 */
public class LeaveDAOImpl implements LeaveDAO {
    private static final Logger LOGGER = Logger.getLogger(LeaveDAOImpl.class.getName());

    @Override
    public Optional<LeaveRequest> findById(Long id) {
        String sql = "SELECT * FROM leave_requests WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LeaveRequest req = mapResultSetToLeave(rs);
                    enrichApplicantDetails(conn, req);
                    return Optional.of(req);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding leave request by ID: " + id, e);
            throw new DataAccessException("Failed to find leave request", e);
        }
        return Optional.empty();
    }

    @Override
    public List<LeaveRequest> findByApplicant(String applicantType, Long applicantId) {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests WHERE applicant_type = ? AND applicant_id = ? ORDER BY applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, applicantType);
            ps.setLong(2, applicantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest req = mapResultSetToLeave(rs);
                    enrichApplicantDetails(conn, req);
                    list.add(req);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching applicant leave requests", e);
            throw new DataAccessException("Failed to fetch applicant leave requests", e);
        }
        return list;
    }

    @Override
    public List<LeaveRequest> findPendingLeaves() {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests WHERE status = 'PENDING' ORDER BY applied_on ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveRequest req = mapResultSetToLeave(rs);
                enrichApplicantDetails(conn, req);
                list.add(req);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching pending leave requests", e);
            throw new DataAccessException("Failed to fetch pending leaves", e);
        }
        return list;
    }

    @Override
    public List<LeaveRequest> findPendingLeavesByApplicantType(String applicantType) {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests WHERE status = 'PENDING' AND applicant_type = ? ORDER BY applied_on ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, applicantType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest req = mapResultSetToLeave(rs);
                    enrichApplicantDetails(conn, req);
                    list.add(req);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching pending leaves by applicant type: " + applicantType, e);
            throw new DataAccessException("Failed to fetch pending leaves by type", e);
        }
        return list;
    }

    @Override
    public List<LeaveRequest> findAll() {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests ORDER BY applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveRequest req = mapResultSetToLeave(rs);
                enrichApplicantDetails(conn, req);
                list.add(req);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all leaves", e);
            throw new DataAccessException("Failed to fetch leave history", e);
        }
        return list;
    }

    @Override
    public Long save(LeaveRequest req) {
        String sql = "INSERT INTO leave_requests (applicant_type, applicant_id, from_date, to_date, reason, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, req.getApplicantType());
            ps.setLong(2, req.getApplicantId());
            ps.setDate(3, req.getFromDate());
            ps.setDate(4, req.getToDate());
            ps.setString(5, req.getReason());
            ps.setString(6, req.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    req.setId(id);
                    return id;
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error submitting leave request", e);
            throw new DataAccessException("Failed to submit leave application: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStatus(Long id, String status, String reviewedBy, String reviewRemarks) {
        String sql = "UPDATE leave_requests SET status = ?, reviewed_by = ?, review_remarks = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, reviewedBy);
            ps.setString(3, reviewRemarks);
            ps.setLong(4, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating leave status for id: " + id, e);
            throw new DataAccessException("Failed to update leave status", e);
        }
    }

    @Override
    public boolean hasOverlappingApprovedLeave(String applicantType, Long applicantId, Date fromDate, Date toDate, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM leave_requests WHERE applicant_type = ? AND applicant_id = ? AND status = 'APPROVED' " +
                "AND from_date <= ? AND to_date >= ?";
        if (excludeId != null) {
            sql += " AND id <> " + excludeId;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, applicantType);
            ps.setLong(2, applicantId);
            ps.setDate(3, toDate);
            ps.setDate(4, fromDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            return false;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking overlapping leave", e);
            throw new DataAccessException("Failed to check overlapping leave dates", e);
        }
    }

    @Override
    public int countPendingLeaves() {
        String sql = "SELECT COUNT(*) FROM leave_requests WHERE status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting pending leaves", e);
            throw new DataAccessException("Failed to count pending leaves", e);
        }
    }

    @Override
    public long getTotalApprovedDays(String applicantType, Long applicantId) {
        String sql = "SELECT from_date, to_date FROM leave_requests WHERE applicant_type = ? AND applicant_id = ? AND status = 'APPROVED'";
        long totalDays = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, applicantType);
            ps.setLong(2, applicantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date f = rs.getDate("from_date");
                    Date t = rs.getDate("to_date");
                    totalDays += DateUtil.daysBetween(f, t);
                }
            }
            return totalDays;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting total approved leave days", e);
            throw new DataAccessException("Failed to calculate approved leave days", e);
        }
    }

    private void enrichApplicantDetails(Connection conn, LeaveRequest req) {
        try {
            if ("STUDENT".equalsIgnoreCase(req.getApplicantType())) {
                String sql = "SELECT name, roll_no, class_name, section FROM students WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, req.getApplicantId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            req.setApplicantName(rs.getString("name"));
                            req.setApplicantCode(rs.getString("roll_no"));
                            req.setApplicantDetails(rs.getString("class_name") + "-" + rs.getString("section"));
                        }
                    }
                }
            } else if ("FACULTY".equalsIgnoreCase(req.getApplicantType())) {
                String sql = "SELECT name, emp_code, subject FROM faculty WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, req.getApplicantId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            req.setApplicantName(rs.getString("name"));
                            req.setApplicantCode(rs.getString("emp_code"));
                            req.setApplicantDetails("Faculty (" + rs.getString("subject") + ")");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to enrich applicant details", e);
        }
    }

    private LeaveRequest mapResultSetToLeave(ResultSet rs) throws SQLException {
        LeaveRequest req = new LeaveRequest();
        req.setId(rs.getLong("id"));
        req.setApplicantType(rs.getString("applicant_type"));
        req.setApplicantId(rs.getLong("applicant_id"));
        req.setFromDate(rs.getDate("from_date"));
        req.setToDate(rs.getDate("to_date"));
        req.setReason(rs.getString("reason"));
        req.setStatus(rs.getString("status"));
        req.setReviewedBy(rs.getString("reviewed_by"));
        req.setAppliedOn(rs.getTimestamp("applied_on"));
        req.setReviewRemarks(rs.getString("review_remarks"));
        return req;
    }
}
