package com.school.ui.components;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Custom table cell renderer displaying colored badge pills for status indicators
 * (e.g. PENDING, APPROVED, REJECTED, PAID, PASS, FAIL).
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    private String currentStatus = "";

    public StatusCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(UIConstants.FONT_SMALL);
        setOpaque(false);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (value != null) {
            currentStatus = value.toString().trim().toUpperCase();
            setText(currentStatus);
        } else {
            currentStatus = "";
            setText("");
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (currentStatus.isEmpty()) {
            super.paintComponent(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int badgeWidth = Math.min(width - 12, g2.getFontMetrics().stringWidth(currentStatus) + 18);
        int badgeHeight = Math.min(height - 8, 24);
        int badgeX = (width - badgeWidth) / 2;
        int badgeY = (height - badgeHeight) / 2;

        java.awt.Color bg;
        java.awt.Color fg;

        switch (currentStatus) {
            case "APPROVED":
            case "PAID":
            case "PASS":
            case "ACTIVE":
                bg = UIConstants.COLOR_SUCCESS_BG;
                fg = UIConstants.COLOR_SUCCESS;
                break;
            case "PENDING":
            case "PARTIAL":
            case "DUE":
                bg = UIConstants.COLOR_WARNING_BG;
                fg = UIConstants.COLOR_WARNING;
                break;
            case "REJECTED":
            case "FAIL":
            case "UNPAID":
            case "INACTIVE":
                bg = UIConstants.COLOR_DANGER_BG;
                fg = UIConstants.COLOR_DANGER;
                break;
            default:
                bg = UIConstants.COLOR_SURFACE_ALT;
                fg = UIConstants.COLOR_TEXT_SECONDARY;
                break;
        }

        // Draw pill background
        g2.setColor(bg);
        g2.fillRoundRect(badgeX, badgeY, badgeWidth, badgeHeight, badgeHeight, badgeHeight);

        // Draw text
        g2.setColor(fg);
        g2.setFont(UIConstants.FONT_REGULAR_BOLD);
        int textX = (width - g2.getFontMetrics().stringWidth(currentStatus)) / 2;
        int textY = (height + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString(currentStatus, textX, textY);

        g2.dispose();
    }
}
