package com.school.ui.components;

import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Modern custom JPasswordField with rounded border, placeholder, and focus highlight.
 */
public class ModernPasswordField extends JPasswordField {

    private String placeholder;
    private boolean isFocused = false;
    private int cornerRadius = 8;

    public ModernPasswordField() {
        this("", 15);
    }

    public ModernPasswordField(String placeholder) {
        this(placeholder, 15);
    }

    public ModernPasswordField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setFont(UIConstants.FONT_REGULAR);
        setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        setBackground(UIConstants.COLOR_SURFACE);
        setCaretColor(UIConstants.COLOR_PRIMARY);
        setOpaque(false);
        setBorder(new EmptyBorder(8, 12, 8, 12));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill background
        g2.setColor(getBackground());
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius);

        // Draw border
        g2.setColor(isFocused ? UIConstants.COLOR_BORDER_FOCUS : UIConstants.COLOR_BORDER);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, cornerRadius, cornerRadius);

        super.paintComponent(g);

        // Draw placeholder if empty and not focused
        if ((getPassword() == null || getPassword().length == 0) && placeholder != null && !placeholder.isEmpty()) {
            g2.setColor(UIConstants.COLOR_TEXT_MUTED);
            g2.setFont(getFont());
            Insets insets = getInsets();
            int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(placeholder, insets.left, y);
        }

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 38));
    }
}
