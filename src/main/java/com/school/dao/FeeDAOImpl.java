package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.FeePayment;
import com.school.model.FeeStructure;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of FeeDAO with transaction-controlled payment recording.
 */
public class FeeDAOImpl implements FeeDAO {
    private static final Logger LOGGER = Logger.getLogger(FeeDAOImpl.class.getName());

    @Override
    public List<FeeStructure> getFeeStructuresByClass(String className) {
        List<FeeStructure> list = new ArrayList<>();
        String sql = "SELECT * FROM fee_structure WHERE class_name = ? ORDER BY due_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToFeeStructure(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching fee structures by class: " + className, e);
            throw new DataAccessException("Failed to fetch fee structures", e);
        }
        return list;
    }

    @Override
    public List<FeeStructure> getAllFeeStructures() {
        List<FeeStructure> list = new ArrayList<>();
        String sql = "SELECT * FROM fee_structure ORDER BY class_name ASC, due_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToFeeStructure(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all fee structures", e);
            throw new DataAccessException("Failed to fetch all fee structures", e);
        }
        return list;
    }

    @Override
    public Long saveFeeStructure(FeeStructure fs) {
        String sql = "INSERT INTO fee_structure (class_name, fee_type, amount, due_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fs.getClassName());
            ps.setString(2, fs.getFeeType());
            ps.setBigDecimal(3, fs.getAmount());
            ps.setDate(4, fs.getDueDate());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    fs.setId(id);
                    return id;
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving fee structure: " + fs.getFeeType(), e);
            throw new DataAccessException("Failed to save fee structure: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFeeStructure(Long id) {
        String sql = "DELETE FROM fee_structure WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting fee structure: " + id, e);
            throw new DataAccessException("Failed to delete fee structure: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FeePayment> getPaymentsByStudent(Long studentId) {
        List<FeePayment> list = new ArrayList<>();
        String sql = "SELECT p.*, s.name as student_name, s.roll_no, s.class_name, s.section, fs.fee_type, fs.amount as total_fee_amount " +
                "FROM fee_payments p " +
                "JOIN students s ON p.student_id = s.id " +
                "JOIN fee_structure fs ON p.fee_structure_id = fs.id " +
                "WHERE p.student_id = ? ORDER BY p.payment_date DESC, p.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToFeePayment(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching student payments: " + studentId, e);
            throw new DataAccessException("Failed to fetch payments for student", e);
        }
        return list;
    }

    @Override
    public List<FeePayment> getAllPayments() {
        List<FeePayment> list = new ArrayList<>();
        String sql = "SELECT p.*, s.name as student_name, s.roll_no, s.class_name, s.section, fs.fee_type, fs.amount as total_fee_amount " +
                "FROM fee_payments p " +
                "JOIN students s ON p.student_id = s.id " +
                "JOIN fee_structure fs ON p.fee_structure_id = fs.id " +
                "ORDER BY p.payment_date DESC, p.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToFeePayment(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all payments", e);
            throw new DataAccessException("Failed to fetch all fee payments", e);
        }
        return list;
    }

    @Override
    public Optional<FeePayment> getPaymentById(Long id) {
        String sql = "SELECT p.*, s.name as student_name, s.roll_no, s.class_name, s.section, fs.fee_type, fs.amount as total_fee_amount " +
                "FROM fee_payments p " +
                "JOIN students s ON p.student_id = s.id " +
                "JOIN fee_structure fs ON p.fee_structure_id = fs.id " +
                "WHERE p.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToFeePayment(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching payment by id: " + id, e);
            throw new DataAccessException("Failed to fetch payment by id", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<FeePayment> getPaymentByReceiptNo(String receiptNo) {
        String sql = "SELECT p.*, s.name as student_name, s.roll_no, s.class_name, s.section, fs.fee_type, fs.amount as total_fee_amount " +
                "FROM fee_payments p " +
                "JOIN students s ON p.student_id = s.id " +
                "JOIN fee_structure fs ON p.fee_structure_id = fs.id " +
                "WHERE p.receipt_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, receiptNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToFeePayment(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching payment by receipt: " + receiptNo, e);
            throw new DataAccessException("Failed to fetch payment by receipt", e);
        }
        return Optional.empty();
    }

    @Override
    public String recordPayment(FeePayment payment) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            if (payment.getReceiptNo() == null || payment.getReceiptNo().trim().isEmpty()) {
                payment.setReceiptNo(generateNextReceiptNo(conn));
            }

            String sql = "INSERT INTO fee_payments (receipt_no, student_id, fee_structure_id, amount_paid, payment_date, payment_mode, remarks) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, payment.getReceiptNo());
                ps.setLong(2, payment.getStudentId());
                ps.setLong(3, payment.getFeeStructureId());
                ps.setBigDecimal(4, payment.getAmountPaid());
                ps.setDate(5, payment.getPaymentDate());
                ps.setString(6, payment.getPaymentMode());
                ps.setString(7, payment.getRemarks());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        payment.setId(rs.getLong(1));
                    }
                }
            }

            conn.commit(); // Commit transaction
            LOGGER.info("Payment committed successfully with receipt: " + payment.getReceiptNo());
            return payment.getReceiptNo();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Rollback failed", ex);
                }
            }
            LOGGER.log(Level.SEVERE, "Error recording fee payment", e);
            throw new DataAccessException("Failed to record fee payment: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error closing connection", e);
                }
            }
        }
    }

    @Override
    public String generateNextReceiptNo() {
        try (Connection conn = DBConnection.getConnection()) {
            return generateNextReceiptNo(conn);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error generating receipt number", e);
            throw new DataAccessException("Failed to generate receipt number", e);
        }
    }

    private String generateNextReceiptNo(Connection conn) throws SQLException {
        String yearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String prefix = "RCP-" + yearMonth + "-";
        String sql = "SELECT receipt_no FROM fee_payments WHERE receipt_no LIKE ? ORDER BY receipt_no DESC LIMIT 1";

        int nextSeq = 1;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastReceipt = rs.getString("receipt_no");
                    if (lastReceipt != null && lastReceipt.length() > prefix.length()) {
                        try {
                            String seqStr = lastReceipt.substring(prefix.length());
                            nextSeq = Integer.parseInt(seqStr) + 1;
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }
        return String.format("%s%04d", prefix, nextSeq);
    }

    @Override
    public BigDecimal getTotalCollectedThisMonth() {
        String sql = "SELECT COALESCE(SUM(amount_paid), 0) FROM fee_payments " +
                "WHERE EXTRACT(MONTH FROM payment_date) = EXTRACT(MONTH FROM CURRENT_DATE) " +
                "AND EXTRACT(YEAR FROM payment_date) = EXTRACT(YEAR FROM CURRENT_DATE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting total fees collected this month", e);
            throw new DataAccessException("Failed to calculate monthly fee total", e);
        }
    }

    @Override
    public BigDecimal getPendingDues(Long studentId, String className) {
        BigDecimal totalDues = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        String feeSql = "SELECT COALESCE(SUM(amount), 0) FROM fee_structure WHERE class_name = ?";
        String paidSql = "SELECT COALESCE(SUM(amount_paid), 0) FROM fee_payments WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(feeSql)) {
                ps1.setString(1, className);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (rs1.next()) {
                        totalDues = rs1.getBigDecimal(1);
                    }
                }
            }
            try (PreparedStatement ps2 = conn.prepareStatement(paidSql)) {
                ps2.setLong(1, studentId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        totalPaid = rs2.getBigDecimal(1);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating pending dues for student: " + studentId, e);
            throw new DataAccessException("Failed to calculate pending dues", e);
        }

        BigDecimal pending = totalDues.subtract(totalPaid);
        return pending.compareTo(BigDecimal.ZERO) > 0 ? pending : BigDecimal.ZERO;
    }

    private FeeStructure mapResultSetToFeeStructure(ResultSet rs) throws SQLException {
        FeeStructure fs = new FeeStructure();
        fs.setId(rs.getLong("id"));
        fs.setClassName(rs.getString("class_name"));
        fs.setFeeType(rs.getString("fee_type"));
        fs.setAmount(rs.getBigDecimal("amount"));
        fs.setDueDate(rs.getDate("due_date"));
        return fs;
    }

    private FeePayment mapResultSetToFeePayment(ResultSet rs) throws SQLException {
        FeePayment fp = new FeePayment();
        fp.setId(rs.getLong("id"));
        fp.setReceiptNo(rs.getString("receipt_no"));
        fp.setStudentId(rs.getLong("student_id"));
        fp.setFeeStructureId(rs.getLong("fee_structure_id"));
        fp.setAmountPaid(rs.getBigDecimal("amount_paid"));
        fp.setPaymentDate(rs.getDate("payment_date"));
        fp.setPaymentMode(rs.getString("payment_mode"));
        fp.setRemarks(rs.getString("remarks"));

        try {
            fp.setStudentName(rs.getString("student_name"));
            fp.setRollNo(rs.getString("roll_no"));
            fp.setClassName(rs.getString("class_name"));
            fp.setSection(rs.getString("section"));
            fp.setFeeType(rs.getString("fee_type"));
            fp.setTotalFeeAmount(rs.getBigDecimal("total_fee_amount"));
        } catch (SQLException ignored) {}

        return fp;
    }
}
