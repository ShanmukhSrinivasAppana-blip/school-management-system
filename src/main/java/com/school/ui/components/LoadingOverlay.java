package com.school.ui.components;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;

/**
 * Semi-transparent glass pane overlay displaying a loading message and indicator
 * during asynchronous background SwingWorker operations.
 */
public class LoadingOverlay extends JPanel {

    private final JLabel messageLabel;

    public LoadingOverlay() {
        this("Processing, please wait...");
    }

    public LoadingOverlay(String defaultMessage) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        setVisible(false);

        // Block mouse interactions when overlay is visible
        addMouseListener(new MouseAdapter() {});

        CardPanel card = new CardPanel(24);
        card.setPreferredSize(new Dimension(280, 110));
        card.setBackgroundColor(UIConstants.COLOR_SURFACE);
        card.setBorderColor(UIConstants.COLOR_PRIMARY);

        messageLabel = new JLabel(defaultMessage, SwingConstants.CENTER);
        messageLabel.setFont(UIConstants.FONT_HEADER);
        messageLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        JLabel subLabel = new JLabel("Please wait while loading data...", SwingConstants.CENTER);
        subLabel.setFont(UIConstants.FONT_SMALL);
        subLabel.setForeground(UIConstants.COLOR_TEXT_SECONDARY);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setOpaque(false);
        content.add(messageLabel, BorderLayout.CENTER);
        content.add(subLabel, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        add(card);
    }

    public void showLoading(String message) {
        messageLabel.setText(message != null ? message : "Loading, please wait...");
        setVisible(true);
        revalidate();
        repaint();
    }

    public void hideLoading() {
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Semi-transparent backdrop
        g2.setColor(new Color(15, 23, 42, 100));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
