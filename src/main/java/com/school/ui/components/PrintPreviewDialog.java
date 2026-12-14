package com.school.ui.components;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.image.BufferedImage;
import java.util.logging.Logger;

/**
 * Modern modal dialog showing an accurate print preview of any java.awt.print.Printable document
 * with zoom capability and direct printer dispatch.
 */
public class PrintPreviewDialog extends JDialog {
    private static final Logger LOGGER = Logger.getLogger(PrintPreviewDialog.class.getName());

    private final Printable printable;
    private final PageFormat pageFormat;
    private final int pageIndex;
    private double zoom = 1.0;
    private PagePreviewPanel previewPanel;

    public PrintPreviewDialog(Component parent, String title, Printable printable, PageFormat pageFormat, int pageIndex) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        this.printable = printable;
        this.pageFormat = pageFormat != null ? pageFormat : createDefaultPageFormat();
        this.pageIndex = pageIndex;

        initComponents();
    }

    private PageFormat createDefaultPageFormat() {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        Paper paper = pf.getPaper();
        // A4 Paper: 595 x 842 points (72 dpi)
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770); // 0.5 inch margins
        pf.setPaper(paper);
        return pf;
    }

    private void initComponents() {
        setSize(780, 840);
        setMinimumSize(new Dimension(640, 600));
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(241, 245, 249));

        // Top Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(UIConstants.COLOR_SURFACE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.COLOR_BORDER));

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        leftTools.setOpaque(false);
        JLabel docTitle = new JLabel("Print Preview (Page " + (pageIndex + 1) + ")");
        docTitle.setFont(UIConstants.FONT_HEADER);
        leftTools.add(docTitle);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rightTools.setOpaque(false);

        ModernButton zoomInBtn = new ModernButton("➕ Zoom In", ModernButton.Variant.OUTLINE);
        zoomInBtn.setPreferredSize(new Dimension(100, 32));
        zoomInBtn.setFont(UIConstants.FONT_SMALL);
        zoomInBtn.addActionListener(e -> {
            zoom = Math.min(zoom + 0.15, 2.0);
            previewPanel.repaint();
        });

        ModernButton zoomOutBtn = new ModernButton("➖ Zoom Out", ModernButton.Variant.OUTLINE);
        zoomOutBtn.setPreferredSize(new Dimension(105, 32));
        zoomOutBtn.setFont(UIConstants.FONT_SMALL);
        zoomOutBtn.addActionListener(e -> {
            zoom = Math.max(zoom - 0.15, 0.5);
            previewPanel.repaint();
        });

        ModernButton printBtn = new ModernButton("🖨️ Print Document", ModernButton.Variant.PRIMARY);
        printBtn.setPreferredSize(new Dimension(150, 32));
        printBtn.setFont(UIConstants.FONT_SMALL);
        printBtn.addActionListener(e -> handlePrint());

        ModernButton closeBtn = new ModernButton("Close", ModernButton.Variant.SECONDARY);
        closeBtn.setPreferredSize(new Dimension(80, 32));
        closeBtn.setFont(UIConstants.FONT_SMALL);
        closeBtn.addActionListener(e -> dispose());

        rightTools.add(zoomOutBtn);
        rightTools.add(zoomInBtn);
        rightTools.add(printBtn);
        rightTools.add(closeBtn);

        toolbar.add(leftTools, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);
        root.add(toolbar, BorderLayout.NORTH);

        // Center Preview Scrollable Area
        previewPanel = new PagePreviewPanel();
        JPanel centerContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 24));
        centerContainer.setOpaque(false);
        centerContainer.add(previewPanel);

        JScrollPane scrollPane = new JScrollPane(centerContainer);
        scrollPane.getViewport().setBackground(new Color(226, 232, 240));
        scrollPane.setBorder(null);
        root.add(scrollPane, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void handlePrint() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(printable, pageFormat);
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "Document sent to printer successfully!", "Print Completed", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (PrinterException e) {
                LOGGER.severe("Print failed: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class PagePreviewPanel extends JPanel {
        public PagePreviewPanel() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                    BorderFactory.createEmptyBorder(0, 0, 0, 0)
            ));
        }

        @Override
        public Dimension getPreferredSize() {
            int w = (int) (pageFormat.getWidth() * zoom);
            int h = (int) (pageFormat.getHeight() * zoom);
            return new Dimension(w, h);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.scale(zoom, zoom);
            try {
                printable.print(g2, pageFormat, pageIndex);
            } catch (PrinterException e) {
                g2.setColor(Color.RED);
                g2.drawString("Preview Error: " + e.getMessage(), 50, 50);
            }
            g2.dispose();
        }
    }
}
