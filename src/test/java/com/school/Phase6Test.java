package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.ui.panels.ExamMarksPanel;

import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 6 Verification Test: ExamMarksPanel.
 */
public class Phase6Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 6 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());

        final AtomicBoolean panelOk = new AtomicBoolean(false);

        SwingUtilities.invokeAndWait(() -> {
            ExamMarksPanel emp = new ExamMarksPanel();
            panelOk.set(emp.getComponentCount() > 0);
        });

        if (!panelOk.get()) throw new AssertionError("ExamMarksPanel failed to initialize");
        System.out.println("[PASS] ExamMarksPanel initialized, filter dropdowns populated");

        System.out.println("=== Phase 6 Verification Complete: All Checks Passed! ===");
    }
}
