package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.Faculty;

import java.sql.Connection;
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
 * JDBC implementation of FacultyDAO.
 */
public class FacultyDAOImpl implements FacultyDAO {
    private static final Logger LOGGER = Logger.getLogger(FacultyDAOImpl.class.getName());

    @Override
    public Optional<Faculty> findById(Long id) {
        String sql = "SELECT * FROM faculty WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToFaculty(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding faculty by ID: " + id, e);
            throw new DataAccessException("Failed to find faculty by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Faculty> findByEmpCode(String empCode) {
        String sql = "SELECT * FROM faculty WHERE emp_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, empCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToFaculty(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding faculty by employee code: " + empCode, e);
            throw new DataAccessException("Failed to find faculty by employee code", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Faculty> findAll() {
        List<Faculty> list = new ArrayList<>();
        String sql = "SELECT * FROM faculty ORDER BY emp_code ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToFaculty(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all faculty", e);
            throw new DataAccessException("Failed to list faculty members", e);
        }
        return list;
    }

    @Override
    public List<Faculty> search(String query) {
        List<Faculty> list = new ArrayList<>();
        String pattern = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = "SELECT * FROM faculty WHERE emp_code LIKE ? OR name LIKE ? OR subject LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY emp_code ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToFaculty(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching faculty with query: " + query, e);
            throw new DataAccessException("Failed to search faculty", e);
        }
        return list;
    }

    @Override
    public Long save(Faculty f) {
        String sql = "INSERT INTO faculty (emp_code, name, subject, qualification, phone, email, joining_date, salary) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getEmpCode());
            ps.setString(2, f.getName());
            ps.setString(3, f.getSubject());
            ps.setString(4, f.getQualification());
            ps.setString(5, f.getPhone());
            ps.setString(6, f.getEmail());
            ps.setDate(7, f.getJoiningDate());
            ps.setBigDecimal(8, f.getSalary());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long generatedId = rs.getLong(1);
                    f.setId(generatedId);
                    return generatedId;
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving faculty member: " + f.getEmpCode(), e);
            throw new DataAccessException("Failed to save faculty: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Faculty f) {
        String sql = "UPDATE faculty SET emp_code = ?, name = ?, subject = ?, qualification = ?, phone = ?, email = ?, joining_date = ?, salary = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getEmpCode());
            ps.setString(2, f.getName());
            ps.setString(3, f.getSubject());
            ps.setString(4, f.getQualification());
            ps.setString(5, f.getPhone());
            ps.setString(6, f.getEmail());
            ps.setDate(7, f.getJoiningDate());
            ps.setBigDecimal(8, f.getSalary());
            ps.setLong(9, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating faculty: " + f.getId(), e);
            throw new DataAccessException("Failed to update faculty: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM faculty WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting faculty: " + id, e);
            throw new DataAccessException("Failed to delete faculty member: " + e.getMessage(), e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM faculty";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting faculty", e);
            throw new DataAccessException("Failed to count faculty", e);
        }
    }

    private Faculty mapResultSetToFaculty(ResultSet rs) throws SQLException {
        Faculty f = new Faculty();
        f.setId(rs.getLong("id"));
        f.setEmpCode(rs.getString("emp_code"));
        f.setName(rs.getString("name"));
        f.setSubject(rs.getString("subject"));
        f.setQualification(rs.getString("qualification"));
        f.setPhone(rs.getString("phone"));
        f.setEmail(rs.getString("email"));
        f.setJoiningDate(rs.getDate("joining_date"));
        f.setSalary(rs.getBigDecimal("salary"));
        f.setCreatedAt(rs.getTimestamp("created_at"));
        return f;
    }
}
