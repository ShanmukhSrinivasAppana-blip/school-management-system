package com.school.util;

import com.school.model.ReportCard;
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
 * Printable implementation that renders an official academic Report Card transcript.
 */
public class ReportCardPrinter implements Printable {

    private final ReportCard reportCard;

    public ReportCardPrinter(ReportCard reportCard) {
        this.reportCard = reportCard;
    }

    public static void showReportCardPreview(Component parent, ReportCard reportCard) {
        ReportCardPrinter printable = new ReportCardPrinter(reportCard);
        PrintPreviewDialog dialog = new PrintPreviewDialog(
                parent,
                "Academic Report Card - " + reportCard.getStudent().getName(),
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
        g2.drawRoundRect(startX - 10, startY - 10, width + 20, 720, 14, 14);

        // Header Background Banner
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(startX - 9, startY - 9, width + 18, 92, 12, 12);

        // School Emblem & Title
        g2.setColor(new Color(30, 58, 138));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.drawString("ST. XAVIER'S INTERNATIONAL ACADEMY", startX + 16, currentY + 24);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(100, 116, 139));
        g2.drawString("Official Academic Transcript & Student Evaluation Report", startX + 16, currentY + 40);
        g2.drawString("100 Academic Boulevard, Springfield • Phone: (555) 019-2831 • info@stxaviers.edu", startX + 16, currentY + 54);

        // Report Card Badge
        g2.setColor(new Color(37, 99, 235));
        g2.fillRoundRect(startX + width - 150, currentY + 14, 140, 26, 6, 6);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString("OFFICIAL TRANSCRIPT", startX + width - 142, currentY + 31);

        currentY += 98;

        // Student & Exam Details Container
        g2.setColor(new Color(248, 250, 252));
        g2.fillRoundRect(startX, currentY, width, 66, 8, 8);
        g2.setColor(new Color(226, 232, 240));
        g2.drawRoundRect(startX, currentY, width, 66, 8, 8);

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.drawString("Student Name: " + reportCard.getStudent().getName(), startX + 14, currentY + 22);
        g2.drawString("Roll Number:  " + reportCard.getStudent().getRollNo(), startX + 14, currentY + 42);

        g2.drawString("Class & Section: " + reportCard.getStudent().getClassName() + " - " + reportCard.getStudent().getSection(), startX + width / 2, currentY + 22);
        g2.drawString("Examination:     " + reportCard.getExam().getName(), startX + width / 2, currentY + 42);

        currentY += 80;

        // Performance KPI Summary Badges Row
        int badgeW = (width - 30) / 4;
        int badgeH = 50;

        drawKpiBadge(g2, startX, currentY, badgeW, badgeH, "TOTAL MARKS",
                reportCard.getTotalMarksObtained().toPlainString() + " / " + reportCard.getTotalMaxMarks().toPlainString(),
                new Color(37, 99, 235), new Color(219, 234, 254));

        drawKpiBadge(g2, startX + badgeW + 10, currentY, badgeW, badgeH, "PERCENTAGE",
                String.format("%.1f%%", reportCard.getOverallPercentage()),
                new Color(13, 148, 136), new Color(204, 251, 241));

        drawKpiBadge(g2, startX + (badgeW + 10) * 2, currentY, badgeW, badgeH, "OVERALL GRADE",
                reportCard.getOverallGrade() + " (" + reportCard.getOverallResult() + ")",
                reportCard.getOverallResult().equals("PASS") ? new Color(16, 185, 129) : new Color(239, 68, 68),
                reportCard.getOverallResult().equals("PASS") ? new Color(209, 250, 229) : new Color(254, 226, 226));

        drawKpiBadge(g2, startX + (badgeW + 10) * 3, currentY, badgeW, badgeH, "CLASS RANK",
                "Rank " + reportCard.getClassRank() + " of " + reportCard.getTotalStudentsInClass(),
                new Color(245, 158, 11), new Color(254, 243, 199));

        currentY += 66;

        // Subjects Table Header
        g2.setColor(new Color(30, 41, 59));
        g2.fillRect(startX, currentY, width, 26);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString("SL", startX + 10, currentY + 17);
        g2.drawString("SUBJECT NAME", startX + 40, currentY + 17);
        g2.drawString("MAX MARKS", startX + width - 260, currentY + 17);
        g2.drawString("OBTAINED", startX + width - 180, currentY + 17);
        g2.drawString("PCT (%)", startX + width - 110, currentY + 17);
        g2.drawString("GRADE", startX + width - 50, currentY + 17);

        currentY += 26;

        // Subjects Table Data Rows
        int sl = 1;
        for (ReportCard.SubjectScore score : reportCard.getSubjectScores()) {
            g2.setColor(sl % 2 == 0 ? new Color(248, 250, 252) : Color.WHITE);
            g2.fillRect(startX, currentY, width, 26);
            g2.setColor(new Color(226, 232, 240));
            g2.drawRect(startX, currentY, width, 26);

            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(String.format("%02d", sl), startX + 10, currentY + 17);
            g2.drawString(score.getSubjectName(), startX + 40, currentY + 17);
            g2.drawString(score.getMaxMarks().toPlainString(), startX + width - 260, currentY + 17);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.drawString(score.getMarksObtained().toPlainString(), startX + width - 180, currentY + 17);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(String.format("%.1f%%", score.getPercentage()), startX + width - 110, currentY + 17);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(score.getGrade().equals("F") ? new Color(239, 68, 68) : new Color(37, 99, 235));
            g2.drawString(score.getGrade(), startX + width - 50, currentY + 17);

            currentY += 26;
            sl++;
        }

        // Summary Total Row
        g2.setColor(new Color(241, 245, 249));
        g2.fillRect(startX, currentY, width, 28);
        g2.setColor(new Color(203, 213, 225));
        g2.drawRect(startX, currentY, width, 28);

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString("GRAND TOTAL / OVERALL", startX + 40, currentY + 18);
        g2.drawString(reportCard.getTotalMaxMarks().toPlainString(), startX + width - 260, currentY + 18);
        g2.drawString(reportCard.getTotalMarksObtained().toPlainString(), startX + width - 180, currentY + 18);
        g2.drawString(String.format("%.1f%%", reportCard.getOverallPercentage()), startX + width - 110, currentY + 18);
        g2.drawString(reportCard.getOverallGrade(), startX + width - 50, currentY + 18);

        currentY += 46;

        // Grading Scale Reference
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        g2.drawString("Grading Scale: A+ (>=90%), A (80-89%), B (70-79%), C (60-69%), D (50-59%), F (<50% Fail). Passing threshold: 40% per subject.", startX, currentY);

        currentY += 48;

        // Signatures Section
        g2.setColor(new Color(203, 213, 225));
        g2.drawLine(startX + 20, currentY, startX + 160, currentY);
        g2.drawLine(startX + width - 160, currentY, startX + width - 20, currentY);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(15, 23, 42));
        g2.drawString("Class Teacher Signature", startX + 30, currentY + 16);
        g2.drawString("Principal / Dean Seal", startX + width - 150, currentY + 16);

        return PAGE_EXISTS;
    }

    private void drawKpiBadge(Graphics2D g2, int x, int y, int w, int h, String label, String val, Color fg, Color bg) {
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, h, 8, 8);
        g2.setColor(new Color(226, 232, 240));
        g2.drawRoundRect(x, y, w, h, 8, 8);

        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
        g2.drawString(label, x + 8, y + 16);

        g2.setColor(fg);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString(val, x + 8, y + 36);
    }
}
