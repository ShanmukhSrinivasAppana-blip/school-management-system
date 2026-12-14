package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.Student;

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
 * JDBC implementation of StudentDAO.
 */
public class StudentDAOImpl implements StudentDAO {
    private static final Logger LOGGER = Logger.getLogger(StudentDAOImpl.class.getName());

    @Override
    public Optional<Student> findById(Long id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding student by ID: " + id, e);
            throw new DataAccessException("Failed to find student by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByRollNo(String rollNo) {
        String sql = "SELECT * FROM students WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding student by roll number: " + rollNo, e);
            throw new DataAccessException("Failed to find student by roll number", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY roll_no ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all students", e);
            throw new DataAccessException("Failed to list students", e);
        }
        return list;
    }

    @Override
    public List<Student> findByClass(String className) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE class_name = ? ORDER BY roll_no ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding students by class: " + className, e);
            throw new DataAccessException("Failed to find students by class", e);
        }
        return list;
    }

    @Override
    public List<Student> search(String query) {
        List<Student> list = new ArrayList<>();
        String pattern = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = "SELECT * FROM students WHERE roll_no LIKE ? OR name LIKE ? OR email LIKE ? OR phone LIKE ? OR class_name LIKE ? ORDER BY roll_no ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching students with query: " + query, e);
            throw new DataAccessException("Failed to search students", e);
        }
        return list;
    }

    @Override
    public List<String> getAllClasses() {
        List<String> classes = new ArrayList<>();
        String sql = "SELECT DISTINCT class_name FROM students ORDER BY class_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                classes.add(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting distinct classes", e);
            throw new DataAccessException("Failed to retrieve classes", e);
        }
        return classes;
    }

    @Override
    public Long save(Student s) {
        String sql = "INSERT INTO students (roll_no, name, dob, gender, class_name, section, guardian_name, phone, email, address, admission_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getName());
            ps.setDate(3, s.getDob());
            ps.setString(4, s.getGender());
            ps.setString(5, s.getClassName());
            ps.setString(6, s.getSection());
            ps.setString(7, s.getGuardianName());
            ps.setString(8, s.getPhone());
            ps.setString(9, s.getEmail());
            ps.setString(10, s.getAddress());
            ps.setDate(11, s.getAdmissionDate());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long generatedId = rs.getLong(1);
                    s.setId(generatedId);
                    return generatedId;
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving student: " + s.getRollNo(), e);
            throw new DataAccessException("Failed to save student: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Student s) {
        String sql = "UPDATE students SET roll_no = ?, name = ?, dob = ?, gender = ?, class_name = ?, section = ?, guardian_name = ?, phone = ?, email = ?, address = ?, admission_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getName());
            ps.setDate(3, s.getDob());
            ps.setString(4, s.getGender());
            ps.setString(5, s.getClassName());
            ps.setString(6, s.getSection());
            ps.setString(7, s.getGuardianName());
            ps.setString(8, s.getPhone());
            ps.setString(9, s.getEmail());
            ps.setString(10, s.getAddress());
            ps.setDate(11, s.getAdmissionDate());
            ps.setLong(12, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating student: " + s.getId(), e);
            throw new DataAccessException("Failed to update student: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting student: " + id, e);
            throw new DataAccessException("Failed to delete student: " + e.getMessage(), e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting students", e);
            throw new DataAccessException("Failed to count students", e);
        }
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setRollNo(rs.getString("roll_no"));
        s.setName(rs.getString("name"));
        s.setDob(rs.getDate("dob"));
        s.setGender(rs.getString("gender"));
        s.setClassName(rs.getString("class_name"));
        s.setSection(rs.getString("section"));
        s.setGuardianName(rs.getString("guardian_name"));
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setAddress(rs.getString("address"));
        s.setAdmissionDate(rs.getDate("admission_date"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
