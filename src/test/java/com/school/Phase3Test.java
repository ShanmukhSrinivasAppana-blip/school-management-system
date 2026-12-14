package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.exception.AuthException;
import com.school.model.Role;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.util.SessionManager;

/**
 * Phase 3 Verification Test: AuthService, SessionManager, and Lockout Logic.
 */
public class Phase3Test {

    public static void main(String[] args) {
        System.out.println("=== Starting Phase 3 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        SessionManager session = SessionManager.getInstance();

        // 1. Test Admin Login
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());
        if (admin == null || admin.getRole() != Role.ADMIN) throw new AssertionError("Admin login failed");
        if (!session.isAdmin()) throw new AssertionError("Session is not admin");
        System.out.println("[PASS] Admin Login: " + session.getDisplayName() + ", role=" + session.getCurrentRole());

        // 2. Test Teacher Login
        User teacher = authService.authenticate("teacher1", "Teacher@123".toCharArray());
        if (teacher == null || teacher.getRole() != Role.TEACHER) throw new AssertionError("Teacher login failed");
        if (!session.isTeacher()) throw new AssertionError("Session is not teacher");
        if (session.getCurrentFaculty() == null) throw new AssertionError("Linked faculty details not populated");
        System.out.println("[PASS] Teacher Login: " + session.getDisplayName() + ", role=" + session.getCurrentRole());

        // 3. Test Student Login
        User student = authService.authenticate("student1", "Student@123".toCharArray());
        if (student == null || student.getRole() != Role.STUDENT) throw new AssertionError("Student login failed");
        if (!session.isStudent()) throw new AssertionError("Session is not student");
        if (session.getCurrentStudent() == null) throw new AssertionError("Linked student details not populated");
        System.out.println("[PASS] Student Login: " + session.getDisplayName() + ", role=" + session.getCurrentRole());

        // 4. Test Logout
        session.logout();
        if (session.isLoggedIn()) throw new AssertionError("Session should be logged out");
        System.out.println("[PASS] Logout successfully cleared session");

        // 5. Test Invalid Password
        try {
            authService.authenticate("admin", "WrongPassword".toCharArray());
            throw new AssertionError("Authentication should have failed for wrong password");
        } catch (AuthException e) {
            System.out.println("[PASS] Expected AuthException for invalid password: " + e.getMessage());
        }

        // 6. Test 5-attempt Lockout Logic
        String targetUser = "lockout_test_user";
        authService.resetFailedAttempts(targetUser);
        for (int i = 1; i <= AuthService.MAX_FAILED_ATTEMPTS; i++) {
            try {
                authService.authenticate(targetUser, "BadPwd".toCharArray());
            } catch (AuthException e) {
                // Expected
            }
        }
        if (!authService.isLockedOut(targetUser)) {
            throw new AssertionError("User should be locked out after 5 attempts");
        }
        try {
            authService.authenticate(targetUser, "AnyPwd".toCharArray());
            throw new AssertionError("Should be blocked by lockout");
        } catch (AuthException e) {
            if (!e.getMessage().contains("locked")) {
                throw new AssertionError("Expected locked message, got: " + e.getMessage());
            }
            System.out.println("[PASS] Account lockout verified: " + e.getMessage());
        }

        System.out.println("=== Phase 3 Verification Complete: All Checks Passed! ===");
    }
}
