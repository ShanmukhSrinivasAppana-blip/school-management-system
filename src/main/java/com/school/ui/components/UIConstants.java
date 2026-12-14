package com.school.ui.components;

import java.awt.Color;
import java.awt.Font;

/**
 * Design system tokens: palette, typography, borders, and margins.
 */
public final class UIConstants {

    private UIConstants() {}

    // Color Palette
    public static final Color COLOR_PRIMARY = new Color(37, 99, 235);         // Royal Blue #2563EB
    public static final Color COLOR_PRIMARY_HOVER = new Color(29, 78, 216);   // Darker Blue #1D4ED8
    public static final Color COLOR_PRIMARY_DARK = new Color(30, 58, 138);    // Navy #1E3A8A
    public static final Color COLOR_ACCENT = new Color(13, 148, 136);         // Teal #0D9488

    public static final Color COLOR_BACKGROUND = new Color(248, 250, 252);     // Slate 50 #F8FAFC
    public static final Color COLOR_SURFACE = new Color(255, 255, 255);        // Pure White
    public static final Color COLOR_SURFACE_ALT = new Color(241, 245, 249);    // Slate 100 #F1F5F9

    public static final Color COLOR_SIDEBAR = new Color(15, 23, 42);          // Slate 900 #0F172A
    public static final Color COLOR_SIDEBAR_HOVER = new Color(30, 41, 59);    // Slate 800 #1E293B
    public static final Color COLOR_SIDEBAR_ACTIVE = new Color(37, 99, 235);  // Active indicator

    public static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42);     // Slate 900
    public static final Color COLOR_TEXT_SECONDARY = new Color(100, 116, 139);// Slate 500
    public static final Color COLOR_TEXT_MUTED = new Color(148, 163, 184);    // Slate 400
    public static final Color COLOR_TEXT_LIGHT = new Color(248, 250, 252);    // Off-white

    public static final Color COLOR_BORDER = new Color(226, 232, 240);        // Slate 200 #E2E8F0
    public static final Color COLOR_BORDER_FOCUS = new Color(59, 130, 246);   // Blue 500

    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);        // Emerald #10B981
    public static final Color COLOR_SUCCESS_BG = new Color(209, 250, 229);    // Light Emerald #D1FAE5
    public static final Color COLOR_WARNING = new Color(245, 158, 11);        // Amber #F59E0B
    public static final Color COLOR_WARNING_BG = new Color(254, 243, 199);    // Light Amber #FEF3C7
    public static final Color COLOR_DANGER = new Color(239, 68, 68);          // Rose Red #EF4444
    public static final Color COLOR_DANGER_BG = new Color(254, 226, 226);     // Light Rose #FEE2E2
    public static final Color COLOR_INFO = new Color(59, 130, 246);           // Info Blue #3B82F6
    public static final Color COLOR_INFO_BG = new Color(219, 234, 254);       // Light Blue #DBEAFE

    // Typography
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font FONT_HEADER = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_REGULAR_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_CODE = new Font("Consolas", Font.PLAIN, 12);
}
