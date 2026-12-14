package com.school.ui;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.dao.FacultyDAO;
import com.school.dao.FacultyDAOImpl;
import com.school.dao.FeeDAO;
import com.school.dao.FeeDAOImpl;
import com.school.dao.LeaveDAO;
import com.school.dao.LeaveDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.model.Role;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.ui.components.CardPanel;
import com.school.ui.components.LoadingOverlay;
import com.school.ui.components.ModernButton;
import com.school.ui.components.UIConstants;
import com.school.util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Main application dashboard containing sidebar navigation, top bar session status,
 * role-based access control, and CardLayout content container.
 */
public class DashboardFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(DashboardFrame.class.getName());

    public static final String CARD_HOME = "HOME";
    public static final String CARD_STUDENTS = "STUDENTS";
    public static final String CARD_FACULTY = "FACULTY";
    public static final String CARD_MARKS = "MARKS";
    public static final String CARD_FEES = "FEES";
    public static final String CARD_REPORTS = "REPORTS";
    public static final String CARD_LEAVES = "LEAVES";

    private final CardLayout cardLayout;
    private final JPanel contentArea;
    private final Map<String, SidebarNavButton> navButtons = new HashMap<>();
    private String activeCardKey = CARD_HOME;

    private JLabel pageTitleLabel;
    private JLabel totalStudentsVal;
    private JLabel totalFacultyVal;
    private JLabel pendingLeavesVal;
    private JLabel monthlyFeesVal;
    private LoadingOverlay loadingOverlay;

    public DashboardFrame() {
        this.cardLayout = new CardLayout();
        this.contentArea = new JPanel(cardLayout);
        this.loadingOverlay = new LoadingOverlay();
        setGlassPane(loadingOverlay);

        initComponents();
        setupRoleAccess();
        loadDashboardStats();
    }

    private void initComponents() {
        setTitle("School Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.COLOR_BACKGROUND);

        // 1. Sidebar Navigation
        JPanel sidebar = createSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // 2. Right Main View (Top Bar + CardLayout Content)
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(UIConstants.COLOR_BACKGROUND);

        JPanel topBar = createTopBar();
        rightPanel.add(topBar, BorderLayout.NORTH);

        // Setup Content Cards
        contentArea.setBackground(UIConstants.COLOR_BACKGROUND);
        contentArea.add(createHomePanel(), CARD_HOME);
        contentArea.add(new com.school.ui.panels.StudentPanel(), CARD_STUDENTS);
        contentArea.add(new com.school.ui.panels.FacultyPanel(), CARD_FACULTY);
        contentArea.add(new com.school.ui.panels.ExamMarksPanel(), CARD_MARKS);
        contentArea.add(new com.school.ui.panels.FeePanel(), CARD_FEES);
        contentArea.add(new com.school.ui.panels.ReportCardPanel(), CARD_REPORTS);
        contentArea.add(new com.school.ui.panels.LeavePanel(), CARD_LEAVES);

        rightPanel.add(contentArea, BorderLayout.CENTER);
        root.add(rightPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UIConstants.COLOR_SIDEBAR);

        // Top Brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        brandPanel.setOpaque(false);
        JLabel logo = new JLabel("🎓");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JLabel brandName = new JLabel("SCHOOLDESK");
        brandName.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 18));
        brandName.setForeground(Color.WHITE);
        brandPanel.add(logo);
        brandPanel.add(brandName);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation Items
        JPanel navContainer = new JPanel();
        navContainer.setLayout(new BoxLayout(navContainer, BoxLayout.Y_AXIS));
        navContainer.setOpaque(false);
        navContainer.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JLabel menuTitle = new JLabel("  MAIN MENU");
        menuTitle.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 11));
        menuTitle.setForeground(new Color(100, 116, 139));
        navContainer.add(menuTitle);
        navContainer.add(Box.createVerticalStrut(10));

        addNavItem(navContainer, CARD_HOME, "📊  Dashboard Overview");
        addNavItem(navContainer, CARD_STUDENTS, "👨‍🎓  Students Directory");
        addNavItem(navContainer, CARD_FACULTY, "👩‍🏫  Faculty & Staff");
        addNavItem(navContainer, CARD_MARKS, "📝  Exam & Marks");
        addNavItem(navContainer, CARD_FEES, "💳  Fee Management");
        addNavItem(navContainer, CARD_REPORTS, "📜  Report Cards");
        addNavItem(navContainer, CARD_LEAVES, "📅  Leave Tracking");

        sidebar.add(navContainer, BorderLayout.CENTER);

        // Bottom status badge
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        String dbType = DBConfig.getInstance().isUsingFallback() ? "Demo DB" : "MySQL 8";
        JLabel dbBadge = new JLabel("● Online: " + dbType);
        dbBadge.setFont(UIConstants.FONT_SMALL);
        dbBadge.setForeground(new Color(52, 211, 153));
        footerPanel.add(dbBadge, BorderLayout.WEST);

        sidebar.add(footerPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavItem(JPanel container, String cardKey, String text) {
        SidebarNavButton btn = new SidebarNavButton(text, cardKey);
        navButtons.put(cardKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setPreferredSize(new Dimension(0, 64));
        topBar.setBackground(UIConstants.COLOR_SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.COLOR_BORDER));

        // Left breadcrumb
        pageTitleLabel = new JLabel("Dashboard Overview");
        pageTitleLabel.setFont(UIConstants.FONT_SUBTITLE);
        pageTitleLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        pageTitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        topBar.add(pageTitleLabel, BorderLayout.WEST);

        // Right user profile & logout
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        rightActions.setOpaque(false);

        SessionManager session = SessionManager.getInstance();
        String roleStr = session.getCurrentRole() != null ? session.getCurrentRole().name() : "GUEST";
        String nameStr = session.getDisplayName();

        JLabel roleBadge = new JLabel(roleStr);
        roleBadge.setFont(UIConstants.FONT_SMALL);
        roleBadge.setForeground(UIConstants.COLOR_PRIMARY);
        roleBadge.setBackground(UIConstants.COLOR_INFO_BG);
        roleBadge.setOpaque(true);
        roleBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JLabel userNameLabel = new JLabel(nameStr);
        userNameLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        userNameLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        ModernButton logoutBtn = new ModernButton("Log Out", ModernButton.Variant.OUTLINE);
        logoutBtn.setPreferredSize(new Dimension(86, 32));
        logoutBtn.setFont(UIConstants.FONT_SMALL);
        logoutBtn.addActionListener(e -> handleLogout());

        rightActions.add(roleBadge);
        rightActions.add(userNameLabel);
        rightActions.add(logoutBtn);
        topBar.add(rightActions, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createHomePanel() {
        JPanel home = new JPanel(new BorderLayout(0, 20));
        home.setOpaque(false);
        home.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Welcome banner
        CardPanel bannerCard = new CardPanel(new BorderLayout());
        bannerCard.setPreferredSize(new Dimension(0, 95));
        bannerCard.setBackgroundColor(UIConstants.COLOR_PRIMARY);
        bannerCard.setBorderColor(null);

        JPanel bannerText = new JPanel();
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        bannerText.setOpaque(false);
        bannerText.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        SessionManager session = SessionManager.getInstance();
        JLabel greet = new JLabel("Welcome back, " + session.getDisplayName() + "!");
        greet.setFont(UIConstants.FONT_TITLE);
        greet.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Role: " + (session.getCurrentRole() != null ? session.getCurrentRole().getDisplayName() : "User") + " • System is active and up-to-date");
        sub.setFont(UIConstants.FONT_REGULAR);
        sub.setForeground(new Color(224, 231, 255));

        bannerText.add(greet);
        bannerText.add(Box.createVerticalStrut(4));
        bannerText.add(sub);
        bannerCard.add(bannerText, BorderLayout.CENTER);

        // 4 KPI Cards Grid
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 110));

        totalStudentsVal = new JLabel("...");
        totalFacultyVal = new JLabel("...");
        pendingLeavesVal = new JLabel("...");
        monthlyFeesVal = new JLabel("...");

        kpiGrid.add(createKpiCard("TOTAL STUDENTS", totalStudentsVal, "👨‍🎓", new Color(37, 99, 235), UIConstants.COLOR_INFO_BG));
        kpiGrid.add(createKpiCard("FACULTY & STAFF", totalFacultyVal, "👩‍🏫", new Color(13, 148, 136), new Color(204, 251, 241)));
        kpiGrid.add(createKpiCard("PENDING LEAVES", pendingLeavesVal, "📅", new Color(245, 158, 11), UIConstants.COLOR_WARNING_BG));
        kpiGrid.add(createKpiCard("FEES THIS MONTH", monthlyFeesVal, "💳", new Color(16, 185, 129), UIConstants.COLOR_SUCCESS_BG));

        // Middle container (Banner + KPIs)
        JPanel topHeader = new JPanel(new BorderLayout(0, 16));
        topHeader.setOpaque(false);
        topHeader.add(bannerCard, BorderLayout.NORTH);
        topHeader.add(kpiGrid, BorderLayout.CENTER);

        home.add(topHeader, BorderLayout.NORTH);

        // Quick Actions & Information Section
        JPanel quickSection = createQuickActionsPanel();
        home.add(quickSection, BorderLayout.CENTER);

        return home;
    }

    private CardPanel createKpiCard(String label, JLabel valueLabel, String icon, Color accentColor, Color iconBg) {
        CardPanel card = new CardPanel(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        card.setBackgroundColor(UIConstants.COLOR_SURFACE);
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setPreferredSize(new Dimension(50, 50));
        iconLabel.setOpaque(true);
        iconLabel.setBackground(iconBg);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SMALL);
        lbl.setForeground(UIConstants.COLOR_TEXT_SECONDARY);

        valueLabel.setFont(UIConstants.FONT_TITLE);
        valueLabel.setForeground(accentColor);

        textPanel.add(lbl);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(valueLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 16, 0));
        wrapper.setOpaque(false);

        // Left: Quick Navigation Shortcuts Card
        CardPanel shortcutsCard = new CardPanel(new BorderLayout(0, 14));
        shortcutsCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel scTitle = new JLabel("Quick Workflows");
        scTitle.setFont(UIConstants.FONT_HEADER);
        shortcutsCard.add(scTitle, BorderLayout.NORTH);

        JPanel scButtons = new JPanel(new GridLayout(2, 2, 10, 10));
        scButtons.setOpaque(false);

        ModernButton btn1 = new ModernButton("👨‍🎓 Students Directory", ModernButton.Variant.OUTLINE);
        btn1.addActionListener(e -> navigateTo(CARD_STUDENTS, "Students Directory"));

        ModernButton btn2 = new ModernButton("📝 Record Exam Marks", ModernButton.Variant.OUTLINE);
        btn2.addActionListener(e -> navigateTo(CARD_MARKS, "Exam & Marks"));

        ModernButton btn3 = new ModernButton("💳 Collect Fees & Receipt", ModernButton.Variant.OUTLINE);
        btn3.addActionListener(e -> navigateTo(CARD_FEES, "Fee Management"));

        ModernButton btn4 = new ModernButton("📅 Review Leaves", ModernButton.Variant.OUTLINE);
        btn4.addActionListener(e -> navigateTo(CARD_LEAVES, "Leave Tracking"));

        scButtons.add(btn1);
        scButtons.add(btn2);
        scButtons.add(btn3);
        scButtons.add(btn4);
        shortcutsCard.add(scButtons, BorderLayout.CENTER);
        wrapper.add(shortcutsCard);

        // Right: System Information Card
        CardPanel infoCard = new CardPanel(new BorderLayout(0, 12));
        infoCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel infoTitle = new JLabel("System Environment");
        infoTitle.setFont(UIConstants.FONT_HEADER);
        infoCard.add(infoTitle, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(4, 1, 6, 6));
        details.setOpaque(false);

        details.add(new JLabel("• Database: " + DBConfig.getInstance().getActiveUrl()));
        details.add(new JLabel("• Driver: " + DBConfig.getInstance().getActiveDriver()));
        details.add(new JLabel("• Java Runtime: " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")"));
        details.add(new JLabel("• Security: SHA-256 + 32-hex Cryptographic Salt Authentication"));

        infoCard.add(details, BorderLayout.CENTER);
        wrapper.add(infoCard);

        return wrapper;
    }

    private void setupRoleAccess() {
        SessionManager session = SessionManager.getInstance();
        Role role = session.getCurrentRole();

        // Highlighting active button
        updateNavSelection(CARD_HOME);

        if (role == Role.ADMIN) {
            // Admin sees all items
            return;
        }

        if (role == Role.TEACHER) {
            // Teachers see: Home, Students (view), Marks, Leaves
            if (navButtons.containsKey(CARD_FACULTY)) navButtons.get(CARD_FACULTY).setVisible(false);
            if (navButtons.containsKey(CARD_FEES)) navButtons.get(CARD_FEES).setVisible(false);
        } else if (role == Role.STUDENT) {
            // Students see: Home, Reports, Fees, Leaves
            if (navButtons.containsKey(CARD_STUDENTS)) navButtons.get(CARD_STUDENTS).setVisible(false);
            if (navButtons.containsKey(CARD_FACULTY)) navButtons.get(CARD_FACULTY).setVisible(false);
            if (navButtons.containsKey(CARD_MARKS)) navButtons.get(CARD_MARKS).setVisible(false);
        }
    }

    public void navigateTo(String cardKey, String title) {
        this.activeCardKey = cardKey;
        pageTitleLabel.setText(title);
        cardLayout.show(contentArea, cardKey);
        updateNavSelection(cardKey);
        if (CARD_HOME.equals(cardKey)) {
            loadDashboardStats();
        }
    }

    public void registerPanel(String cardKey, JPanel panel) {
        contentArea.add(panel, cardKey);
    }

    private void updateNavSelection(String activeKey) {
        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(activeKey));
        }
    }

    public void loadDashboardStats() {
        SwingWorker<DashboardStats, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardStats doInBackground() {
                StudentDAO studentDAO = new StudentDAOImpl();
                FacultyDAO facultyDAO = new FacultyDAOImpl();
                LeaveDAO leaveDAO = new LeaveDAOImpl();
                FeeDAO feeDAO = new FeeDAOImpl();

                int students = studentDAO.countAll();
                int faculty = facultyDAO.countAll();
                int pendingLeaves = leaveDAO.countPendingLeaves();
                BigDecimal monthlyFees = feeDAO.getTotalCollectedThisMonth();

                return new DashboardStats(students, faculty, pendingLeaves, monthlyFees);
            }

            @Override
            protected void done() {
                try {
                    DashboardStats stats = get();
                    totalStudentsVal.setText(String.valueOf(stats.students));
                    totalFacultyVal.setText(String.valueOf(stats.faculty));
                    pendingLeavesVal.setText(String.valueOf(stats.pendingLeaves));
                    monthlyFeesVal.setText("$" + stats.monthlyFees.toPlainString());
                } catch (Exception e) {
                    LOGGER.warning("Could not load dashboard stats: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private static class DashboardStats {
        final int students;
        final int faculty;
        final int pendingLeaves;
        final BigDecimal monthlyFees;

        DashboardStats(int students, int faculty, int pendingLeaves, BigDecimal monthlyFees) {
            this.students = students;
            this.faculty = faculty;
            this.pendingLeaves = pendingLeaves;
            this.monthlyFees = monthlyFees;
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out of your session?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            });
        }
    }

    /**
     * Inner custom sidebar navigation button with active border indicator.
     */
    private class SidebarNavButton extends JPanel {
        private final String text;
        private final String cardKey;
        private boolean isActive = false;
        private boolean isHovered = false;

        public SidebarNavButton(String text, String cardKey) {
            this.text = text;
            this.cardKey = cardKey;
            setOpaque(false);
            setPreferredSize(new Dimension(218, 42));
            setMaximumSize(new Dimension(218, 42));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    String cleanTitle = text.replaceAll("[^a-zA-Z &]", "").trim();
                    navigateTo(cardKey, cleanTitle);
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (isActive) {
                g2.setColor(UIConstants.COLOR_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, width, height, 8, 8);
                // Active indicator line
                g2.setColor(UIConstants.COLOR_SIDEBAR_ACTIVE);
                g2.fillRect(0, 6, 4, height - 12);
            } else if (isHovered) {
                g2.setColor(new Color(30, 41, 59, 120));
                g2.fillRoundRect(0, 0, width, height, 8, 8);
            }

            g2.setColor(isActive ? Color.WHITE : UIConstants.COLOR_TEXT_LIGHT);
            g2.setFont(isActive ? UIConstants.FONT_REGULAR_BOLD : UIConstants.FONT_REGULAR);
            int textY = (height + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(text, 16, textY);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        // Test runner for DashboardFrame
        DBConfig.getInstance().setUseFallback(true);
        DBConnection.initializeDatabase();
        User admin = new AuthService().authenticate("admin", "Admin@123".toCharArray());

        SwingUtilities.invokeLater(() -> {
            DashboardFrame frame = new DashboardFrame();
            frame.setVisible(true);
        });
    }
}
