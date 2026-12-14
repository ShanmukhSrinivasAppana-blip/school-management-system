package com.school.ui;

import com.school.config.DBConfig;
import com.school.config.DBConnection;
import com.school.exception.AuthException;
import com.school.model.Role;
import com.school.model.User;
import com.school.service.AuthService;
import com.school.ui.components.CardPanel;
import com.school.ui.components.LoadingOverlay;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernPasswordField;
import com.school.ui.components.ModernTextField;
import com.school.ui.components.UIConstants;
import com.school.util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.logging.Logger;

/**
 * Modern login frame with credentials authentication, role auto-detection,
 * show/hide password toggle, lockout protection, and DB status handling.
 */
public class LoginFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(LoginFrame.class.getName());

    private final AuthService authService;
    private ModernTextField usernameField;
    private ModernPasswordField passwordField;
    private JCheckBox showPasswordCheck;
    private JLabel errorLabel;
    private ModernButton loginButton;
    private JLabel dbStatusLabel;
    private ModernButton dbRetryButton;
    private LoadingOverlay loadingOverlay;

    public LoginFrame() {
        this.authService = new AuthService();
        initComponents();
        checkDatabaseStatus();
    }

    private void initComponents() {
        setTitle("School Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setMinimumSize(new Dimension(840, 520));
        setLocationRelativeTo(null);

        // Glass pane loading overlay
        loadingOverlay = new LoadingOverlay("Authenticating, please wait...");
        setGlassPane(loadingOverlay);

        JPanel mainContainer = new JPanel(new GridLayout(1, 2));
        mainContainer.setBackground(UIConstants.COLOR_BACKGROUND);

        // Left Branding Panel
        JPanel leftBrandPanel = createLeftBrandPanel();
        mainContainer.add(leftBrandPanel);

        // Right Login Form Panel
        JPanel rightLoginPanel = createRightLoginPanel();
        mainContainer.add(rightLoginPanel);

        setContentPane(mainContainer);

        // Default enter key triggers login
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel createLeftBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIConstants.COLOR_SIDEBAR);
        panel.setBorder(BorderFactory.createEmptyBorder(48, 44, 48, 44));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel emblemLabel = new JLabel("🎓");
        emblemLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        emblemLabel.setForeground(UIConstants.COLOR_PRIMARY);

        JLabel titleLabel = new JLabel("SCHOOLDESK");
        titleLabel.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Enterprise School Management");
        subtitleLabel.setFont(UIConstants.FONT_HEADER);
        subtitleLabel.setForeground(UIConstants.COLOR_TEXT_MUTED);

        JLabel quoteLabel = new JLabel("<html><body style='width: 260px; line-height: 1.4; color: #94A3B8;'>" +
                "Empowering administration, educators, and learners with a unified, high-performance desktop platform." +
                "</body></html>");
        quoteLabel.setFont(UIConstants.FONT_REGULAR);

        // Feature bullet items
        JPanel featuresPanel = new JPanel();
        featuresPanel.setLayout(new BoxLayout(featuresPanel, BoxLayout.Y_AXIS));
        featuresPanel.setOpaque(false);

        addFeatureBullet(featuresPanel, "✓ Complete Student & Faculty Directory");
        addFeatureBullet(featuresPanel, "✓ Examination Marks & Gradebook");
        addFeatureBullet(featuresPanel, "✓ Fee Collection & Print Receipts");
        addFeatureBullet(featuresPanel, "✓ Official Report Cards & Leave System");

        content.add(emblemLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(titleLabel);
        content.add(subtitleLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(quoteLabel);
        content.add(Box.createVerticalStrut(32));
        content.add(featuresPanel);

        panel.add(content, BorderLayout.CENTER);

        JLabel versionLabel = new JLabel("Version 1.0.0 • Java 17 Swing Edition");
        versionLabel.setFont(UIConstants.FONT_SMALL);
        versionLabel.setForeground(UIConstants.COLOR_TEXT_MUTED);
        panel.add(versionLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void addFeatureBullet(JPanel parent, String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.FONT_REGULAR);
        label.setForeground(new Color(203, 213, 225));
        parent.add(label);
        parent.add(Box.createVerticalStrut(8));
    }

    private JPanel createRightLoginPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIConstants.COLOR_BACKGROUND);

        CardPanel formCard = new CardPanel(new BorderLayout());
        formCard.setPreferredSize(new Dimension(390, 470));
        formCard.setBackgroundColor(UIConstants.COLOR_SURFACE);
        formCard.setBorderColor(UIConstants.COLOR_BORDER);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel welcomeLabel = new JLabel("Sign In");
        welcomeLabel.setFont(UIConstants.FONT_TITLE);
        welcomeLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        JLabel instructionLabel = new JLabel("Enter your credentials to access your portal");
        instructionLabel.setFont(UIConstants.FONT_REGULAR);
        instructionLabel.setForeground(UIConstants.COLOR_TEXT_SECONDARY);

        // Quick login fill chips for convenient testing
        JPanel quickChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        quickChipsPanel.setOpaque(false);
        JLabel fillPrompt = new JLabel("Demo fill:");
        fillPrompt.setFont(UIConstants.FONT_SMALL);
        fillPrompt.setForeground(UIConstants.COLOR_TEXT_MUTED);
        quickChipsPanel.add(fillPrompt);

        quickChipsPanel.add(createDemoChip("Admin", "admin", "Admin@123"));
        quickChipsPanel.add(createDemoChip("Teacher", "teacher1", "Teacher@123"));
        quickChipsPanel.add(createDemoChip("Student", "student1", "Student@123"));

        // Username Field
        JLabel usernameLabel = new JLabel("Username / ID");
        usernameLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        usernameLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        usernameField = new ModernTextField("Username (e.g. admin, teacher1)", 20);

        // Password Field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        passwordLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        passwordField = new ModernPasswordField("Enter your password", 20);

        // Show/Hide password toggle
        showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setFont(UIConstants.FONT_SMALL);
        showPasswordCheck.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        showPasswordCheck.setOpaque(false);
        showPasswordCheck.setFocusPainted(false);
        showPasswordCheck.addActionListener(e -> {
            if (showPasswordCheck.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        // Error message label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UIConstants.FONT_SMALL);
        errorLabel.setForeground(UIConstants.COLOR_DANGER);

        // Login Action Button
        loginButton = new ModernButton("Sign In to Account", ModernButton.Variant.PRIMARY);
        loginButton.setFont(UIConstants.FONT_HEADER);
        loginButton.addActionListener(e -> handleLogin());

        // Database status bar in footer
        JPanel dbStatusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        dbStatusPanel.setOpaque(false);
        dbStatusLabel = new JLabel("Checking database...");
        dbStatusLabel.setFont(UIConstants.FONT_SMALL);
        dbStatusLabel.setForeground(UIConstants.COLOR_TEXT_MUTED);

        dbRetryButton = new ModernButton("Retry", ModernButton.Variant.OUTLINE);
        dbRetryButton.setFont(UIConstants.FONT_SMALL);
        dbRetryButton.setPreferredSize(new Dimension(65, 26));
        dbRetryButton.setVisible(false);
        dbRetryButton.addActionListener(e -> checkDatabaseStatus());

        dbStatusPanel.add(dbStatusLabel);
        dbStatusPanel.add(dbRetryButton);

        // Layout assembling
        inner.add(welcomeLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(instructionLabel);
        inner.add(Box.createVerticalStrut(10));
        inner.add(quickChipsPanel);
        inner.add(Box.createVerticalStrut(12));

        inner.add(usernameLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(usernameField);
        inner.add(Box.createVerticalStrut(12));

        inner.add(passwordLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(passwordField);
        inner.add(Box.createVerticalStrut(6));

        inner.add(showPasswordCheck);
        inner.add(Box.createVerticalStrut(6));
        inner.add(errorLabel);
        inner.add(Box.createVerticalStrut(12));

        inner.add(loginButton);
        inner.add(Box.createVerticalStrut(14));
        inner.add(dbStatusPanel);

        formCard.add(inner, BorderLayout.CENTER);
        wrapper.add(formCard);

        return wrapper;
    }

    private JLabel createDemoChip(String roleName, String u, String p) {
        JLabel chip = new JLabel(roleName);
        chip.setFont(UIConstants.FONT_SMALL);
        chip.setForeground(UIConstants.COLOR_PRIMARY);
        chip.setBackground(UIConstants.COLOR_INFO_BG);
        chip.setOpaque(true);
        chip.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chip.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                usernameField.setText(u);
                passwordField.setText(p);
                errorLabel.setText(" ");
            }
        });
        return chip;
    }

    private void checkDatabaseStatus() {
        dbStatusLabel.setText("Connecting to database...");
        dbStatusLabel.setForeground(UIConstants.COLOR_TEXT_MUTED);
        dbRetryButton.setVisible(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                boolean primaryConnected = DBConnection.testConnection();
                if (primaryConnected) {
                    try {
                        DBConnection.initializeDatabase();
                        return true;
                    } catch (Exception e) {
                        LOGGER.warning("DB init failed: " + e.getMessage());
                        return false;
                    }
                } else {
                    // Automatically activate Demo / In-Memory database so the user can immediately test
                    LOGGER.info("MySQL 8 server not detected on localhost:3306. Activating instant Demo Database...");
                    DBConfig.getInstance().setUseFallback(true);
                    try {
                        DBConnection.initializeDatabase();
                        return true;
                    } catch (Exception e) {
                        LOGGER.severe("Demo DB init failed: " + e.getMessage());
                        return false;
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        boolean isDemo = DBConfig.getInstance().isUsingFallback();
                        dbStatusLabel.setText("● Connected: " + (isDemo ? "Demo Database (Full Seed Data)" : "MySQL 8"));
                        dbStatusLabel.setForeground(UIConstants.COLOR_SUCCESS);
                        dbRetryButton.setText(isDemo ? "Try MySQL" : "Reconnect");
                        dbRetryButton.setVisible(isDemo);
                    } else {
                        dbStatusLabel.setText("● DB Offline");
                        dbStatusLabel.setForeground(UIConstants.COLOR_WARNING);
                        dbRetryButton.setVisible(true);
                    }
                } catch (Exception e) {
                    dbStatusLabel.setText("● DB Connection Error");
                    dbStatusLabel.setForeground(UIConstants.COLOR_DANGER);
                    dbRetryButton.setVisible(true);
                }
            }
        };
        worker.execute();
    }

    private void promptDatabaseOptions() {
        if (!DBConfig.getInstance().isUsingFallback()) {
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Cannot connect to MySQL server at localhost:3306.\n\n" +
                            "Would you like to:\n" +
                            "1. Use built-in In-Memory / Demo Database with full seed data\n" +
                            "2. Keep MySQL and Retry connection\n\n" +
                            "(You can configure credentials in db.properties)",
                    "Database Offline",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new Object[]{"Use Demo Database", "Retry MySQL", "Exit"},
                    "Use Demo Database"
            );

            if (choice == 0) { // Demo Database
                DBConfig.getInstance().setUseFallback(true);
                checkDatabaseStatus();
            } else if (choice == 1) { // Retry
                checkDatabaseStatus();
            } else if (choice == 2) { // Exit
                System.exit(0);
            }
        }
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty()) {
            errorLabel.setText("Please enter your username.");
            usernameField.requestFocusInWindow();
            return;
        }

        if (password.length == 0) {
            errorLabel.setText("Please enter your password.");
            passwordField.requestFocusInWindow();
            return;
        }

        errorLabel.setText(" ");
        loginButton.setEnabled(false);
        loadingOverlay.showLoading("Authenticating " + username + "...");

        // Offload authentication call to SwingWorker (DB off the EDT)
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return authService.authenticate(username, password);
            }

            @Override
            protected void done() {
                loadingOverlay.hideLoading();
                loginButton.setEnabled(true);
                try {
                    User user = get();
                    onLoginSuccess(user);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    String message = cause.getMessage() != null ? cause.getMessage() : "Authentication failed.";
                    errorLabel.setText("<html><body style='width: 320px; color: #EF4444;'>" + message + "</body></html>");
                    LOGGER.warning("Login failed for " + username + ": " + message);
                }
            }
        };
        worker.execute();
    }

    private void onLoginSuccess(User user) {
        LOGGER.info("Authentication verified for: " + user.getUsername() + ", Role: " + user.getRole());
        dispose(); // Close login frame

        // Open DashboardFrame
        SwingUtilities.invokeLater(() -> {
            try {
                // DashboardFrame will be launched here (Phase 4)
                Class<?> dashboardClass = Class.forName("com.school.ui.DashboardFrame");
                java.lang.reflect.Constructor<?> ctor = dashboardClass.getConstructor();
                JFrame dashboard = (JFrame) ctor.newInstance();
                dashboard.setVisible(true);
            } catch (ClassNotFoundException e) {
                // If DashboardFrame is not yet compiled, show success dialog for Phase 3 testing
                JOptionPane.showMessageDialog(
                        null,
                        "Login Successful!\n\n" +
                                "Welcome, " + SessionManager.getInstance().getDisplayName() + "\n" +
                                "Role: " + user.getRole() + "\n" +
                                "Session active: " + SessionManager.getInstance().isLoggedIn(),
                        "Authentication Succeeded",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception e) {
                LOGGER.severe("Error launching dashboard: " + e.getMessage());
            }
        });
    }

    public static void main(String[] args) {
        // Set system or Nimbus Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
