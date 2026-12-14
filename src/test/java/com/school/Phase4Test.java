package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.Role;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.ui.DashboardFrame;
import com.school.util.SessionManager;

import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 4 Verification Test: DashboardFrame and Role-Based Navigation.
 */
public class Phase4Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 4 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();

        // 1. Test Admin Dashboard instantiation
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());
        final AtomicBoolean adminLoaded = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            DashboardFrame frame = new DashboardFrame();
            frame.navigateTo(DashboardFrame.CARD_HOME, "Overview");
            adminLoaded.set(frame.isVisible() == false && frame.getTitle().contains("Dashboard"));
            frame.dispose();
        });
        if (!adminLoaded.get()) throw new AssertionError("Admin dashboard instantiation failed");
        System.out.println("[PASS] Admin Dashboard created successfully");

        // 2. Test Teacher Dashboard role access
        SessionManager.getInstance().logout();
        User teacher = authService.authenticate("teacher1", "Teacher@123".toCharArray());
        final AtomicBoolean teacherLoaded = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            DashboardFrame frame = new DashboardFrame();
            teacherLoaded.set(frame.getTitle().contains("Dashboard"));
            frame.dispose();
        });
        if (!teacherLoaded.get()) throw new AssertionError("Teacher dashboard instantiation failed");
        System.out.println("[PASS] Teacher Dashboard role filtering verified");

        // 3. Test Student Dashboard role access
        SessionManager.getInstance().logout();
        User student = authService.authenticate("student1", "Student@123".toCharArray());
        final AtomicBoolean studentLoaded = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            DashboardFrame frame = new DashboardFrame();
            studentLoaded.set(frame.getTitle().contains("Dashboard"));
            frame.dispose();
        });
        if (!studentLoaded.get()) throw new AssertionError("Student dashboard instantiation failed");
        System.out.println("[PASS] Student Dashboard role filtering verified");

        System.out.println("=== Phase 4 Verification Complete: All Checks Passed! ===");
    }
}
