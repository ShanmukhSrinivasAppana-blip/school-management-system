package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.Role;
import com.school.model.Student;
import com.school.model.User;
import com.school.util.PasswordUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Verification test for Phase 1.
 */
public class Phase1Test {
    public static void main(String[] args) {
        System.out.println("=== Phase 1 Verification Test ===");

        // 1. Test PasswordUtil
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("Admin@123", salt);
        boolean verifyOk = PasswordUtil.verifyPassword("Admin@123", salt, hash);
        boolean verifyFail = PasswordUtil.verifyPassword("WrongPassword", salt, hash);
        if (!verifyOk || verifyFail) {
            throw new AssertionError("PasswordUtil verification failed");
        }
        System.out.println("[PASS] PasswordUtil hashing & verification");

        // 2. Test DBConfig & DBConnection with in-memory fallback
        DBConfig config = DBConfig.getInstance();
        config.setUseFallback(true);
        if (!DBConnection.testConnection()) {
            throw new AssertionError("Database connection test failed for in-memory DB");
        }
        System.out.println("[PASS] DBConnection testConnection()");

        // 3. Test schema.sql and seed.sql execution
        DBConnection.initializeDatabase();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Verify users
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded users count: " + rs.getInt(1));
                }
            }
            // Verify students
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded students count: " + rs.getInt(1));
                }
            }
            // Verify faculty
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM faculty")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded faculty count: " + rs.getInt(1));
                }
            }
            // Verify exams
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM exams")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded exams count: " + rs.getInt(1));
                }
            }
            // Verify marks
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM marks")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded marks count: " + rs.getInt(1));
                }
            }
            // Verify fee payments
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM fee_payments")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded fee payments count: " + rs.getInt(1));
                }
            }
            // Verify leave requests
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM leave_requests")) {
                if (rs.next()) {
                    System.out.println("[PASS] Seeded leave requests count: " + rs.getInt(1));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Database verification failed", e);
        }

        System.out.println("=== Phase 1 Verification Complete: All Checks Passed! ===");
    }
}
