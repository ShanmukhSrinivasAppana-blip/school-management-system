package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.ReportCard;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.service.ReportCardService;
import com.school.ui.panels.ReportCardPanel;
import com.school.util.ReportCardPrinter;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 8 Verification Test: ReportCardService, ReportCardPrinter, and ReportCardPanel.
 */
public class Phase8Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 8 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());

        // 1. Test ReportCardService
        ReportCardService service = new ReportCardService();
        ReportCard card = service.generateReportCard(1L, 1L); // Alice Green, Mid-Term Exam

        if (card == null) throw new AssertionError("Report card generation returned null");
        if (card.getSubjectScores().isEmpty()) throw new AssertionError("No subject scores in report card");
        if (card.getClassRank() <= 0) throw new AssertionError("Class rank not computed");
        if (!"PASS".equals(card.getOverallResult())) throw new AssertionError("Alice should have PASS result");

        System.out.printf("[PASS] ReportCard generated for %s: %.1f%%, Grade %s, Rank %d of %d, Result: %s%n",
                card.getStudent().getName(),
                card.getOverallPercentage(),
                card.getOverallGrade(),
                card.getClassRank(),
                card.getTotalStudentsInClass(),
                card.getOverallResult());

        // 2. Test ReportCardPrinter Printable rendering
        ReportCardPrinter printer = new ReportCardPrinter(card);
        BufferedImage img = new BufferedImage(595, 842, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        PageFormat pf = new PageFormat();
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        pf.setPaper(paper);

        int result = printer.print(g2, pf, 0);
        g2.dispose();

        if (result != Printable.PAGE_EXISTS) {
            throw new AssertionError("ReportCardPrinter failed to render page 0");
        }
        System.out.println("[PASS] ReportCardPrinter rendered transcript page successfully");

        // 3. Test ReportCardPanel initialization
        final AtomicBoolean panelOk = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            ReportCardPanel rcp = new ReportCardPanel();
            panelOk.set(rcp.getComponentCount() > 0);
        });

        if (!panelOk.get()) throw new AssertionError("ReportCardPanel failed to initialize");
        System.out.println("[PASS] ReportCardPanel initialized on Swing EDT");

        System.out.println("=== Phase 8 Verification Complete: All Checks Passed! ===");
    }
}
