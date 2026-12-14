package com.school.ui.components;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern custom JButton with rounded corners, smooth hover effects, and styled variants.
 */
public class ModernButton extends JButton {

    public enum Variant {
        PRIMARY, SECONDARY, DANGER, SUCCESS, OUTLINE
    }

    private final Variant variant;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 8;

    public ModernButton(String text) {
        this(text, Variant.PRIMARY);
    }

    public ModernButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(UIConstants.FONT_REGULAR_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        Color bg;
        Color fg;
        Color borderColor = null;

        if (!isEnabled()) {
            bg = UIConstants.COLOR_SURFACE_ALT;
            fg = UIConstants.COLOR_TEXT_MUTED;
            borderColor = UIConstants.COLOR_BORDER;
        } else {
            switch (variant) {
                case PRIMARY:
                    bg = isPressed ? UIConstants.COLOR_PRIMARY_DARK :
                         (isHovered ? UIConstants.COLOR_PRIMARY_HOVER : UIConstants.COLOR_PRIMARY);
                    fg = Color.WHITE;
                    break;
                case DANGER:
                    bg = isPressed ? new Color(185, 28, 28) :
                         (isHovered ? new Color(220, 38, 38) : UIConstants.COLOR_DANGER);
                    fg = Color.WHITE;
                    break;
                case SUCCESS:
                    bg = isPressed ? new Color(4, 120, 87) :
                         (isHovered ? new Color(5, 150, 105) : UIConstants.COLOR_SUCCESS);
                    fg = Color.WHITE;
                    break;
                case OUTLINE:
                    bg = isHovered ? UIConstants.COLOR_SURFACE_ALT : UIConstants.COLOR_SURFACE;
                    fg = isHovered ? UIConstants.COLOR_PRIMARY : UIConstants.COLOR_TEXT_PRIMARY;
                    borderColor = isHovered ? UIConstants.COLOR_PRIMARY : UIConstants.COLOR_BORDER;
                    break;
                case SECONDARY:
                default:
                    bg = isPressed ? new Color(203, 213, 225) :
                         (isHovered ? new Color(226, 232, 240) : UIConstants.COLOR_SURFACE_ALT);
                    fg = UIConstants.COLOR_TEXT_PRIMARY;
                    borderColor = UIConstants.COLOR_BORDER;
                    break;
            }
        }

        // Draw background
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Draw border if needed
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        // Draw text
        g2.setColor(fg);
        g2.setFont(getFont());
        int textX = (width - g2.getFontMetrics().stringWidth(getText())) / 2;
        int textY = (height + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension original = super.getPreferredSize();
        return new Dimension(Math.max(original.width + 28, 90), Math.max(original.height + 14, 38));
    }
}
