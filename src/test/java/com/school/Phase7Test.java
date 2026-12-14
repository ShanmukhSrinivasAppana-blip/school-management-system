package com.school;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.model.FeePayment;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.service.FeeService;
import com.school.ui.panels.FeePanel;
import com.school.util.DateUtil;
import com.school.util.ReceiptPrinter;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phase 7 Verification Test: FeePanel, FeeService, and ReceiptPrinter.
 */
public class Phase7Test {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Starting Phase 7 Verification Test ===");

        // Setup in-memory DB and seed
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();

        AuthService authService = new AuthService();
        User admin = authService.authenticate("admin", "Admin@123".toCharArray());

        // 1. Test FeeService payment processing
        FeeService feeService = new FeeService();
        FeePayment payment = feeService.processPayment(
                2L,
                2L,
                new BigDecimal("5000.00"),
                DateUtil.today(),
                "ONLINE",
                "Phase 7 Test Payment"
        );

        if (payment == null || payment.getReceiptNo() == null || !payment.getReceiptNo().startsWith("RCP-")) {
            throw new AssertionError("Payment processing failed to issue receipt");
        }
        System.out.println("[PASS] FeeService processed payment with receipt: " + payment.getReceiptNo());

        // 2. Test ReceiptPrinter Printable execution
        ReceiptPrinter printer = new ReceiptPrinter(payment);
        BufferedImage img = new BufferedImage(600, 800, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        PageFormat pf = new PageFormat();
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        pf.setPaper(paper);

        int result = printer.print(g2, pf, 0);
        g2.dispose();

        if (result != Printable.PAGE_EXISTS) {
            throw new AssertionError("ReceiptPrinter failed to render page 0");
        }
        System.out.println("[PASS] ReceiptPrinter rendered receipt layout successfully");

        // 3. Test FeePanel initialization
        final AtomicBoolean panelOk = new AtomicBoolean(false);
        SwingUtilities.invokeAndWait(() -> {
            FeePanel fp = new FeePanel();
            panelOk.set(fp.getComponentCount() > 0);
        });

        if (!panelOk.get()) throw new AssertionError("FeePanel failed to initialize");
        System.out.println("[PASS] FeePanel initialized with tabs and dues calculator");

        System.out.println("=== Phase 7 Verification Complete: All Checks Passed! ===");
    }
}
