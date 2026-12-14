package com.school.util;

import com.school.model.FeePayment;
import com.school.ui.components.PrintPreviewDialog;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;

/**
 * Printable implementation that renders an official, beautifully formatted Fee Payment Receipt.
 */
public class ReceiptPrinter implements Printable {

    private final FeePayment payment;

    public ReceiptPrinter(FeePayment payment) {
        this.payment = payment;
    }

    public static void showReceiptPreview(Component parent, FeePayment payment) {
        ReceiptPrinter printable = new ReceiptPrinter(payment);
        PrintPreviewDialog dialog = new PrintPreviewDialog(
                parent,
                "Official Fee Receipt - " + payment.getReceiptNo(),
                printable,
                null,
                0
        );
        dialog.setVisible(true);
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2 = (Graphics2D) graphics;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int startX = (int) pageFormat.getImageableX() + 20;
        int startY = (int) pageFormat.getImageableY() + 20;
        int width = (int) pageFormat.getImageableWidth() - 40;

        int currentY = startY;

        // Outer Decorative Border
        g2.setColor(new Color(30, 58, 138)); // Deep Navy
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawRoundRect(startX - 10, startY - 10, width + 20, 520, 12, 12);

        // Header Background Banner
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(startX - 9, startY - 9, width + 18, 90, 10, 10);

        // School Emblem & Title
        g2.setColor(new Color(30, 58, 138));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.drawString("ST. XAVIER'S INTERNATIONAL ACADEMY", startX + 16, currentY + 22);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(100, 116, 139));
        g2.drawString("Affiliated to National Education Board • CBSE / ICSE Curriculum", startX + 16, currentY + 38);
        g2.drawString("100 Academic Boulevard, Springfield • Phone: (555) 019-2831 • info@stxaviers.edu", startX + 16, currentY + 52);

        // Receipt Pill Tag
        g2.setColor(new Color(37, 99, 235));
        g2.fillRoundRect(startX + width - 150, currentY + 12, 140, 26, 6, 6);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.drawString("OFFICIAL RECEIPT", startX + width - 136, currentY + 29);

        currentY += 95;

        // Metadata Bar
        g2.setColor(new Color(226, 232, 240));
        g2.drawLine(startX, currentY, startX + width, currentY);
        currentY += 16;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(15, 23, 42));
        g2.drawString("Receipt No: " + payment.getReceiptNo(), startX, currentY);
        g2.drawString("Date: " + DateUtil.formatDate(payment.getPaymentDate()), startX + width - 160, currentY);
        currentY += 18;

        g2.drawString("Payment Mode: " + payment.getPaymentMode(), startX, currentY);
        g2.setColor(new Color(16, 185, 129));
        g2.drawString("Status: PAYMENT CONFIRMED", startX + width - 160, currentY);
        currentY += 22;

        // Student Info Box
        g2.setColor(new Color(248, 250, 252));
        g2.fillRoundRect(startX, currentY, width, 68, 8, 8);
        g2.setColor(new Color(226, 232, 240));
        g2.drawRoundRect(startX, currentY, width, 68, 8, 8);

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.drawString("Student Name: " + (payment.getStudentName() != null ? payment.getStudentName() : "Student #" + payment.getStudentId()), startX + 14, currentY + 22);
        g2.drawString("Roll Number:  " + (payment.getRollNo() != null ? payment.getRollNo() : "--"), startX + 14, currentY + 42);

        g2.drawString("Class & Section: " + (payment.getClassName() != null ? payment.getClassName() + " - " + payment.getSection() : "--"), startX + width / 2, currentY + 22);
        g2.drawString("Academic Year:   2026 - 2027", startX + width / 2, currentY + 42);

        currentY += 84;

        // Fee Breakdown Table Header
        g2.setColor(new Color(30, 41, 59));
        g2.fillRect(startX, currentY, width, 26);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString("SL", startX + 10, currentY + 17);
        g2.drawString("FEE COMPONENT DESCRIPTION", startX + 45, currentY + 17);
        g2.drawString("SCHEDULED DUE", startX + width - 190, currentY + 17);
        g2.drawString("AMOUNT PAID", startX + width - 90, currentY + 17);

        currentY += 26;

        // Fee Breakdown Table Row
        g2.setColor(Color.WHITE);
        g2.fillRect(startX, currentY, width, 32);
        g2.setColor(new Color(226, 232, 240));
        g2.drawRect(startX, currentY, width, 32);

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.drawString("01", startX + 10, currentY + 20);
        g2.drawString(payment.getFeeType() != null ? payment.getFeeType() : "Term Fee Component", startX + 45, currentY + 20);

        String scheduled = payment.getTotalFeeAmount() != null ? "$" + payment.getTotalFeeAmount().toPlainString() : "--";
        g2.drawString(scheduled, startX + width - 190, currentY + 20);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(16, 185, 129));
        g2.drawString("$" + payment.getAmountPaid().toPlainString(), startX + width - 90, currentY + 20);

        currentY += 42;

        // Total Summary Box
        int totalBoxW = 240;
        int totalBoxX = startX + width - totalBoxW;
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(totalBoxX, currentY, totalBoxW, 36, 6, 6);
        g2.setColor(new Color(203, 213, 225));
        g2.drawRoundRect(totalBoxX, currentY, totalBoxW, 36, 6, 6);

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString("Total Paid Amount:", totalBoxX + 14, currentY + 23);
        g2.setColor(new Color(37, 99, 235));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString("$" + payment.getAmountPaid().toPlainString(), totalBoxX + totalBoxW - 85, currentY + 23);

        currentY += 46;

        // Remarks
        if (payment.getRemarks() != null && !payment.getRemarks().trim().isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 10));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString("Remarks: " + payment.getRemarks().trim(), startX, currentY);
            currentY += 16;
        }

        // Bottom Signature and Notice
        currentY += 40;
        g2.setColor(new Color(203, 213, 225));
        g2.drawLine(startX, currentY, startX + 160, currentY);
        g2.drawLine(startX + width - 160, currentY, startX + width, currentY);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        g2.setColor(new Color(100, 116, 139));
        g2.drawString("Student / Parent Signature", startX + 18, currentY + 14);
        g2.drawString("Authorized Bursar Signature", startX + width - 146, currentY + 14);

        currentY += 34;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 8));
        g2.drawString("Notice: This is a system-generated electronic receipt. Retain for academic & tax verification.", startX + width / 4, currentY);

        return PAGE_EXISTS;
    }
}
