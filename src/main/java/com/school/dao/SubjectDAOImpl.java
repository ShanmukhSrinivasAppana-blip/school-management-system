package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.Subject;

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
 * JDBC implementation of SubjectDAO.
 */
public class SubjectDAOImpl implements SubjectDAO {
    private static final Logger LOGGER = Logger.getLogger(SubjectDAOImpl.class.getName());

    @Override
    public Optional<Subject> findById(Long id) {
        String sql = "SELECT * FROM subjects WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Subject(rs.getLong("id"), rs.getString("name"), rs.getString("class_name")));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding subject by ID: " + id, e);
            throw new DataAccessException("Failed to find subject by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Subject> findByClassName(String className) {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE class_name = ? ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Subject(rs.getLong("id"), rs.getString("name"), rs.getString("class_name")));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding subjects for class: " + className, e);
            throw new DataAccessException("Failed to find subjects by class", e);
        }
        return list;
    }

    @Override
    public List<Subject> findAll() {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY class_name ASC, name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Subject(rs.getLong("id"), rs.getString("name"), rs.getString("class_name")));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all subjects", e);
            throw new DataAccessException("Failed to find all subjects", e);
        }
        return list;
    }

    @Override
    public Long save(Subject s) {
        String sql = "INSERT INTO subjects (name, class_name) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getClassName());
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
            LOGGER.log(Level.SEVERE, "Error saving subject: " + s.getName(), e);
            throw new DataAccessException("Failed to save subject: " + e.getMessage(), e);
        }
    }
}
