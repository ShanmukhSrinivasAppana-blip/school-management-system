package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.exception.ValidationException;
import com.school.model.LeaveRequest;
import com.school.model.Role;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.service.LeaveService;
import com.school.ui.panels.LeavePanel;

import javax.swing.SwingUtilities;
import java.sql.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 9 Verification Test: LeaveService and LeavePanel.
 */
public class Phase9Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 9 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());

        LeaveService leaveService = new LeaveService();

        // 1. Test Apply Leave
        Date from = Date.valueOf("2026-12-01");
        Date to = Date.valueOf("2026-12-03");
        Long leaveId = leaveService.applyLeave("STUDENT", 5L, from, to, "Attending cousin wedding");

        if (leaveId == null) throw new AssertionError("Failed to apply leave");
        System.out.println("[PASS] Applied leave with ID: " + leaveId);

        // 2. Test Review Leave (Approve)
        leaveService.reviewLeave(leaveId, "APPROVED", "teacher1", "Approved. Enjoy.");
        System.out.println("[PASS] Leave ID " + leaveId + " approved by teacher1");

        // 3. Test Overlap validation
        try {
            leaveService.applyLeave("STUDENT", 5L, Date.valueOf("2026-12-02"), Date.valueOf("2026-12-05"), "Another reason");
            throw new AssertionError("Overlap should have been blocked");
        } catch (ValidationException e) {
            System.out.println("[PASS] Overlap successfully detected and blocked: " + e.getMessage());
        }

        // 4. Test Pending leaves filtering for teacher vs admin
        List<LeaveRequest> teacherReviewables = leaveService.getPendingLeavesForReview(Role.TEACHER);
        for (LeaveRequest r : teacherReviewables) {
            if (!"STUDENT".equalsIgnoreCase(r.getApplicantType())) {
                throw new AssertionError("Teacher should only see student leaves for review");
            }
        }
        System.out.println("[PASS] Role-based review filtering verified (Teachers only see Student leaves)");

        // 5. Test LeavePanel initialization
        final AtomicBoolean panelOk = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            LeavePanel lp = new LeavePanel();
            panelOk.set(lp.getComponentCount() > 0);
        });

        if (!panelOk.get()) throw new AssertionError("LeavePanel failed to initialize");
        System.out.println("[PASS] LeavePanel initialized on Swing EDT");

        System.out.println("=== Phase 9 Verification Complete: All Checks Passed! ===");
    }
}
