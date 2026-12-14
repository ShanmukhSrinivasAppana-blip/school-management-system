package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.Exam;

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
 * JDBC implementation of ExamDAO.
 */
public class ExamDAOImpl implements ExamDAO {
    private static final Logger LOGGER = Logger.getLogger(ExamDAOImpl.class.getName());

    @Override
    public Optional<Exam> findById(Long id) {
        String sql = "SELECT * FROM exams WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Exam(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("class_name"),
                            rs.getDate("exam_date"),
                            rs.getInt("max_marks")
                    ));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding exam by ID: " + id, e);
            throw new DataAccessException("Failed to find exam by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Exam> findByClassName(String className) {
        List<Exam> list = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE class_name = ? ORDER BY exam_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Exam(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("class_name"),
                            rs.getDate("exam_date"),
                            rs.getInt("max_marks")
                    ));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding exams for class: " + className, e);
            throw new DataAccessException("Failed to find exams for class", e);
        }
        return list;
    }

    @Override
    public List<Exam> findAll() {
        List<Exam> list = new ArrayList<>();
        String sql = "SELECT * FROM exams ORDER BY exam_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Exam(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("class_name"),
                        rs.getDate("exam_date"),
                        rs.getInt("max_marks")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all exams", e);
            throw new DataAccessException("Failed to find all exams", e);
        }
        return list;
    }

    @Override
    public Long save(Exam exam) {
        String sql = "INSERT INTO exams (name, class_name, exam_date, max_marks) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exam.getName());
            ps.setString(2, exam.getClassName());
            ps.setDate(3, exam.getExamDate());
            ps.setInt(4, exam.getMaxMarks());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long generatedId = rs.getLong(1);
                    exam.setId(generatedId);
                    return generatedId;
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving exam: " + exam.getName(), e);
            throw new DataAccessException("Failed to save exam: " + e.getMessage(), e);
        }
    }
}
