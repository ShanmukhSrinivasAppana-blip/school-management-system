package com.school.dao;

import com.school.config.DBConnection;
import com.school.exception.DataAccessException;
import com.school.model.Mark;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of MarkDAO with transaction-safe batch operations.
 */
public class MarkDAOImpl implements MarkDAO {
    private static final Logger LOGGER = Logger.getLogger(MarkDAOImpl.class.getName());

    @Override
    public Optional<Mark> findByStudentExamSubject(Long studentId, Long examId, Long subjectId) {
        String sql = "SELECT m.*, s.name as subject_name, st.name as student_name, st.roll_no, e.max_marks, e.name as exam_name " +
                "FROM marks m " +
                "JOIN subjects s ON m.subject_id = s.id " +
                "JOIN students st ON m.student_id = st.id " +
                "JOIN exams e ON m.exam_id = e.id " +
                "WHERE m.student_id = ? AND m.exam_id = ? AND m.subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, examId);
            ps.setLong(3, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMark(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding mark", e);
            throw new DataAccessException("Failed to find mark", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Mark> findByStudentAndExam(Long studentId, Long examId) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name as subject_name, st.name as student_name, st.roll_no, e.max_marks, e.name as exam_name " +
                "FROM marks m " +
                "JOIN subjects s ON m.subject_id = s.id " +
                "JOIN students st ON m.student_id = st.id " +
                "JOIN exams e ON m.exam_id = e.id " +
                "WHERE m.student_id = ? AND m.exam_id = ? " +
                "ORDER BY s.id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToMark(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching student marks", e);
            throw new DataAccessException("Failed to fetch student marks", e);
        }
        return list;
    }

    @Override
    public List<Mark> findByExamAndSubject(Long examId, Long subjectId) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name as subject_name, st.name as student_name, st.roll_no, e.max_marks, e.name as exam_name " +
                "FROM marks m " +
                "JOIN subjects s ON m.subject_id = s.id " +
                "JOIN students st ON m.student_id = st.id " +
                "JOIN exams e ON m.exam_id = e.id " +
                "WHERE m.exam_id = ? AND m.subject_id = ? " +
                "ORDER BY st.roll_no ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, examId);
            ps.setLong(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToMark(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching marks by exam and subject", e);
            throw new DataAccessException("Failed to fetch marks", e);
        }
        return list;
    }

    @Override
    public void saveOrUpdateBatch(List<Mark> marks) {
        if (marks == null || marks.isEmpty()) {
            return;
        }

        String checkSql = "SELECT id FROM marks WHERE student_id = ? AND exam_id = ? AND subject_id = ?";
        String updateSql = "UPDATE marks SET marks_obtained = ? WHERE id = ?";
        String insertSql = "INSERT INTO marks (student_id, exam_id, subject_id, marks_obtained) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement insertPs = conn.prepareStatement(insertSql)) {

                for (Mark m : marks) {
                    if (m.getMarksObtained() == null) continue;

                    checkPs.setLong(1, m.getStudentId());
                    checkPs.setLong(2, m.getExamId());
                    checkPs.setLong(3, m.getSubjectId());

                    Long existingId = null;
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next()) {
                            existingId = rs.getLong("id");
                        }
                    }

                    if (existingId != null) {
                        updatePs.setBigDecimal(1, m.getMarksObtained());
                        updatePs.setLong(2, existingId);
                        updatePs.addBatch();
                    } else {
                        insertPs.setLong(1, m.getStudentId());
                        insertPs.setLong(2, m.getExamId());
                        insertPs.setLong(3, m.getSubjectId());
                        insertPs.setBigDecimal(4, m.getMarksObtained());
                        insertPs.addBatch();
                    }
                }

                updatePs.executeBatch();
                insertPs.executeBatch();
                conn.commit(); // Commit transaction
                LOGGER.info("Successfully batch saved " + marks.size() + " marks.");
            } catch (SQLException e) {
                if (conn != null) {
                    conn.rollback(); // Rollback on failure
                }
                LOGGER.log(Level.SEVERE, "Transaction rolled back during batch marks save", e);
                throw new DataAccessException("Transaction failed while saving marks: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection error during batch marks save", e);
            throw new DataAccessException("Failed to execute batch marks save", e);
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

    private Mark mapResultSetToMark(ResultSet rs) throws SQLException {
        Mark m = new Mark();
        m.setId(rs.getLong("id"));
        m.setStudentId(rs.getLong("student_id"));
        m.setExamId(rs.getLong("exam_id"));
        m.setSubjectId(rs.getLong("subject_id"));
        m.setMarksObtained(rs.getBigDecimal("marks_obtained"));

        try {
            m.setStudentName(rs.getString("student_name"));
            m.setRollNo(rs.getString("roll_no"));
            m.setSubjectName(rs.getString("subject_name"));
            m.setExamName(rs.getString("exam_name"));
            m.setMaxMarks(rs.getInt("max_marks"));
        } catch (SQLException ignored) {
            // Joined columns might not be present in basic query
        }
        return m;
    }
}
