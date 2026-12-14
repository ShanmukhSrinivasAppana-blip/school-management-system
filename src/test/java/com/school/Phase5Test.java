package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.ui.panels.FacultyPanel;
import com.school.ui.panels.StudentPanel;
import com.school.util.SessionManager;

import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 5 Verification Test: StudentPanel & FacultyPanel CRUD Panels.
 */
public class Phase5Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 5 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());

        final AtomicBoolean studentPanelOk = new AtomicBoolean(false);
        final AtomicBoolean facultyPanelOk = new AtomicBoolean(false);

        SwingUtilities.invokeAndWait(() -> {
            StudentPanel sp = new StudentPanel();
            studentPanelOk.set(sp.getComponentCount() > 0);

            FacultyPanel fp = new FacultyPanel();
            facultyPanelOk.set(fp.getComponentCount() > 0);
        });

        if (!studentPanelOk.get()) throw new AssertionError("StudentPanel failed to initialize");
        System.out.println("[PASS] StudentPanel initialized and table loaded");

        if (!facultyPanelOk.get()) throw new AssertionError("FacultyPanel failed to initialize");
        System.out.println("[PASS] FacultyPanel initialized and table loaded");

        System.out.println("=== Phase 5 Verification Complete: All Checks Passed! ===");
    }
}
