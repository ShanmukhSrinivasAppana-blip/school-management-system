package com.school.ui.components;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Modern JTable with alternating row colors, styled headers, and comfortable padding.
 */
public class ModernTable extends JTable {

    public ModernTable() {
        this(null);
    }

    public ModernTable(TableModel model) {
        super(model);
        setRowHeight(36);
        setFont(UIConstants.FONT_REGULAR);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(UIConstants.COLOR_INFO_BG);
        setSelectionForeground(UIConstants.COLOR_PRIMARY_DARK);
        setFocusable(true);

        // Header configuration
        JTableHeader header = getTableHeader();
        header.setFont(UIConstants.FONT_REGULAR_BOLD);
        header.setBackground(UIConstants.COLOR_SURFACE_ALT);
        header.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(new MatteBorder(0, 0, 1, 0, UIConstants.COLOR_BORDER));
        header.setReorderingAllowed(false);

        // Default cell renderer with padding and alternating row stripes
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 12));

                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(UIConstants.COLOR_SURFACE);
                    } else {
                        c.setBackground(UIConstants.COLOR_BACKGROUND);
                    }
                    c.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
                } else {
                    c.setBackground(UIConstants.COLOR_INFO_BG);
                    c.setForeground(UIConstants.COLOR_PRIMARY_DARK);
                }
                return c;
            }
        });
    }

    public static JScrollPane createModernScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UIConstants.COLOR_SURFACE);
        scrollPane.setBorder(new MatteBorder(1, 1, 1, 1, UIConstants.COLOR_BORDER));
        return scrollPane;
    }
}
