package com.school.ui.panels;

import com.school.dao.FacultyDAO;
import com.school.dao.FacultyDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Faculty;
import com.school.model.LeaveRequest;
import com.school.model.Role;
import com.school.model.Student;
import com.school.service.LeaveService;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.ModernTextField;
import com.school.ui.components.StatusCellRenderer;
import com.school.ui.components.UIConstants;
import com.school.util.DateUtil;
import com.school.util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Date;
import java.util.List;
import java.util.logging.Logger;

/**
 * Leave Management Panel supporting student & faculty leave applications,
 * teacher/admin review workflow, overlap validation, and historical summary.
 */
public class LeavePanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(LeavePanel.class.getName());

    private final LeaveService leaveService;
    private final StudentDAO studentDAO;
    private final FacultyDAO facultyDAO;

    private JTabbedPane tabbedPane;

    // Tab 1: Apply
    private JComboBox<String> applicantTypeCombo;
    private JComboBox<ApplicantItem> applicantCombo;
    private ModernTextField fromDateField;
    private ModernTextField toDateField;
    private ModernTextField reasonField;
    private JLabel daysRequestedVal;
    private JLabel totalApprovedDaysVal;

    // Tab 2: Review (Admin/Teacher)
    private ModernTable pendingTable;
    private DefaultTableModel pendingTableModel;
    private ModernTextField reviewRemarksField;
    private ModernButton approveBtn;
    private ModernButton rejectBtn;

    // Tab 3: History
    private ModernTable historyTable;
    private DefaultTableModel historyTableModel;
    private JComboBox<String> statusFilterCombo;

    public static class ApplicantItem {
        final Long id;
        final String name;
        final String code;

        public ApplicantItem(Long id, String name, String code) {
            this.id = id;
            this.name = name;
            this.code = code;
        }

        @Override
        public String toString() {
            return code + " - " + name;
        }
    }

    public LeavePanel() {
        this.leaveService = new LeaveService();
        this.studentDAO = new StudentDAOImpl();
        this.facultyDAO = new FacultyDAOImpl();

        initComponents();
        loadInitialData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.COLOR_BACKGROUND);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.FONT_HEADER);

        // Tab 1: Apply For Leave
        tabbedPane.addTab("📝  Apply For Leave", createApplyTab());

        // Tab 2: Review Workflow (For Admin and Teacher)
        SessionManager session = SessionManager.getInstance();
        if (session.isAdmin() || session.isTeacher()) {
            tabbedPane.addTab("⚖️  Review Pending Leaves", createReviewTab());
        }

        // Tab 3: Leave History
        tabbedPane.addTab("📜  Leave History & Records", createHistoryTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createApplyTab() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.60);
        split.setBorder(null);
        split.setOpaque(false);

        // Form Card
        CardPanel formCard = new CardPanel(new BorderLayout(0, 14));
        formCard.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel fTitle = new JLabel("Submit Leave Application");
        fTitle.setFont(UIConstants.FONT_TITLE);
        formCard.add(fTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 2, 4, 2);

        int y = 0;
        applicantTypeCombo = new JComboBox<>(new String[]{"STUDENT", "FACULTY"});
        applicantTypeCombo.addActionListener(e -> onApplicantTypeChanged());

        applicantCombo = new JComboBox<>();
        applicantCombo.addActionListener(e -> updateApprovedDaysBadge());

        Date today = DateUtil.today();
        fromDateField = new ModernTextField(DateUtil.formatIsoDate(today));
        toDateField = new ModernTextField(DateUtil.formatIsoDate(today));
        reasonField = new ModernTextField("Reason for leave (medical, personal, family...)");

        addFormField(fields, gbc, y++, "Applicant Category *", applicantTypeCombo);
        addFormField(fields, gbc, y++, "Select Applicant *", applicantCombo);

        JPanel dateRow = new JPanel(new GridLayout(1, 2, 8, 0));
        dateRow.setOpaque(false);
        dateRow.add(fromDateField);
        dateRow.add(toDateField);
        addFormField(fields, gbc, y++, "Date Range (From & To: YYYY-MM-DD) *", dateRow);

        addFormField(fields, gbc, y++, "Detailed Reason *", reasonField);

        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        formCard.add(scroll, BorderLayout.CENTER);

        // Submit Button
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBar.setOpaque(false);
        ModernButton submitBtn = new ModernButton("Submit Leave Request", ModernButton.Variant.PRIMARY);
        submitBtn.setPreferredSize(new Dimension(190, 36));
        submitBtn.addActionListener(e -> handleApplyLeave());
        btnBar.add(submitBtn);
        formCard.add(btnBar, BorderLayout.SOUTH);

        // Right Balance Card
        JPanel rightContainer = new JPanel(new BorderLayout(0, 16));
        rightContainer.setOpaque(false);
        rightContainer.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        CardPanel balanceCard = new CardPanel(new BorderLayout(0, 12));
        balanceCard.setBorderColor(UIConstants.COLOR_ACCENT);

        JLabel bTitle = new JLabel("Leave Summary & Entitlement");
        bTitle.setFont(UIConstants.FONT_HEADER);
        balanceCard.add(bTitle, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(2, 1, 10, 14));
        stats.setOpaque(false);

        JPanel s1 = new JPanel(new BorderLayout());
        s1.setBackground(new Color(204, 251, 241));
        s1.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel l1 = new JLabel("TOTAL APPROVED LEAVE DAYS (THIS YEAR)");
        l1.setFont(UIConstants.FONT_SMALL);
        l1.setForeground(new Color(15, 118, 110));
        totalApprovedDaysVal = new JLabel("0 Days");
        totalApprovedDaysVal.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 26));
        totalApprovedDaysVal.setForeground(new Color(15, 118, 110));
        s1.add(l1, BorderLayout.NORTH);
        s1.add(totalApprovedDaysVal, BorderLayout.CENTER);

        JPanel s2 = new JPanel(new BorderLayout());
        s2.setBackground(UIConstants.COLOR_SURFACE_ALT);
        s2.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel l2 = new JLabel("POLICY & NOTICE");
        l2.setFont(UIConstants.FONT_SMALL);
        l2.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        JLabel note = new JLabel("<html><body style='width: 200px; color: #475569; font-size: 11px;'>" +
                "• Overlapping leave applications are blocked automatically.<br>" +
                "• Student requests reviewed by teachers/admin.<br>" +
                "• Faculty requests reviewed by admin." +
                "</body></html>");
        s2.add(l2, BorderLayout.NORTH);
        s2.add(note, BorderLayout.CENTER);

        stats.add(s1);
        stats.add(s2);
        balanceCard.add(stats, BorderLayout.CENTER);
        rightContainer.add(balanceCard, BorderLayout.NORTH);

        split.setLeftComponent(formCard);
        split.setRightComponent(rightContainer);
        root.add(split, BorderLayout.CENTER);

        return root;
    }

    private JPanel createReviewTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Pending Applications Awaiting Review");
        title.setFont(UIConstants.FONT_TITLE);
        root.add(title, BorderLayout.NORTH);

        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        String[] cols = {"ID", "Type", "Applicant Name", "Code", "Class / Dept", "From Date", "To Date", "Days", "Reason"};
        pendingTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        pendingTable = new ModernTable(pendingTableModel);
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pendingTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        pendingTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        pendingTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        pendingTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        pendingTable.getColumnModel().getColumn(4).setPreferredWidth(95);
        pendingTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        pendingTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        pendingTable.getColumnModel().getColumn(7).setPreferredWidth(55);
        pendingTable.getColumnModel().getColumn(8).setPreferredWidth(210);

        JScrollPane scroll = ModernTable.createModernScrollPane(pendingTable);
        card.add(scroll, BorderLayout.CENTER);

        // Bottom Review Action Controls
        JPanel actionPanel = new JPanel(new BorderLayout(12, 0));
        actionPanel.setOpaque(false);

        JPanel leftRemarks = new JPanel(new BorderLayout(0, 2));
        leftRemarks.setOpaque(false);
        JLabel rLbl = new JLabel("Reviewer Remarks (Optional)");
        rLbl.setFont(UIConstants.FONT_SMALL);
        reviewRemarksField = new ModernTextField("e.g. Approved. Homework to be completed upon return.");
        leftRemarks.add(rLbl, BorderLayout.NORTH);
        leftRemarks.add(reviewRemarksField, BorderLayout.CENTER);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 14));
        rightButtons.setOpaque(false);

        approveBtn = new ModernButton("✅  Approve Leave", ModernButton.Variant.SUCCESS);
        approveBtn.setPreferredSize(new Dimension(150, 36));
        approveBtn.addActionListener(e -> handleReviewDecision("APPROVED"));

        rejectBtn = new ModernButton("❌  Reject Leave", ModernButton.Variant.DANGER);
        rejectBtn.setPreferredSize(new Dimension(140, 36));
        rejectBtn.addActionListener(e -> handleReviewDecision("REJECTED"));

        rightButtons.add(approveBtn);
        rightButtons.add(rejectBtn);

        actionPanel.add(leftRemarks, BorderLayout.CENTER);
        actionPanel.add(rightButtons, BorderLayout.EAST);
        card.add(actionPanel, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private JPanel createHistoryTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Leave Applications & Audit Records");
        title.setFont(UIConstants.FONT_TITLE);
        topBar.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setOpaque(false);

        statusFilterCombo = new JComboBox<>(new String[]{"All Statuses", "PENDING", "APPROVED", "REJECTED"});
        statusFilterCombo.setPreferredSize(new Dimension(140, 36));
        statusFilterCombo.addActionListener(e -> loadLeaveHistory());

        ModernButton refreshBtn = new ModernButton("Refresh", ModernButton.Variant.OUTLINE);
        refreshBtn.setPreferredSize(new Dimension(80, 36));
        refreshBtn.addActionListener(e -> loadLeaveHistory());

        filterBar.add(statusFilterCombo);
        filterBar.add(refreshBtn);
        topBar.add(filterBar, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        CardPanel card = new CardPanel(new BorderLayout());
        card.setBorderColor(UIConstants.COLOR_BORDER);

        String[] cols = {"ID", "Type", "Applicant Name", "Code", "From Date", "To Date", "Days", "Reason", "Status", "Reviewed By", "Remarks"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        historyTable = new ModernTable(historyTableModel);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(75);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(50);
        historyTable.getColumnModel().getColumn(7).setPreferredWidth(170);
        historyTable.getColumnModel().getColumn(8).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(9).setPreferredWidth(90);
        historyTable.getColumnModel().getColumn(10).setPreferredWidth(150);

        // Status badge pill renderer on column 8
        historyTable.getColumnModel().getColumn(8).setCellRenderer(new StatusCellRenderer());

        card.add(ModernTable.createModernScrollPane(historyTable), BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        return root;
    }

    private void addFormField(JPanel parent, GridBagConstraints gbc, int y, String labelText, javax.swing.JComponent field) {
        gbc.gridy = y;
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.FONT_SMALL);
        label.setForeground(UIConstants.COLOR_TEXT_SECONDARY);

        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.add(label, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);

        parent.add(p, gbc);
    }

    private void loadInitialData() {
        SessionManager session = SessionManager.getInstance();

        if (session.isStudent()) {
            applicantTypeCombo.setSelectedItem("STUDENT");
            applicantTypeCombo.setEnabled(false);
        } else if (session.isTeacher()) {
            applicantTypeCombo.setSelectedItem("FACULTY");
        }

        onApplicantTypeChanged();
        loadPendingLeaves();
        loadLeaveHistory();
    }

    private void onApplicantTypeChanged() {
        String type = (String) applicantTypeCombo.getSelectedItem();
        if (type == null) return;

        SwingWorker<List<ApplicantItem>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<ApplicantItem> doInBackground() {
                SessionManager session = SessionManager.getInstance();

                if ("STUDENT".equalsIgnoreCase(type)) {
                    if (session.isStudent() && session.getCurrentStudent() != null) {
                        Student s = session.getCurrentStudent();
                        return List.of(new ApplicantItem(s.getId(), s.getName(), s.getRollNo()));
                    }
                    return studentDAO.findAll().stream()
                            .map(s -> new ApplicantItem(s.getId(), s.getName(), s.getRollNo()))
                            .toList();
                } else {
                    if (session.isTeacher() && session.getCurrentFaculty() != null) {
                        Faculty f = session.getCurrentFaculty();
                        return List.of(new ApplicantItem(f.getId(), f.getName(), f.getEmpCode()));
                    }
                    return facultyDAO.findAll().stream()
                            .map(f -> new ApplicantItem(f.getId(), f.getName(), f.getEmpCode()))
                            .toList();
                }
            }

            @Override
            protected void done() {
                try {
                    List<ApplicantItem> items = get();
                    applicantCombo.removeAllItems();
                    for (ApplicantItem item : items) {
                        applicantCombo.addItem(item);
                    }
                    if (SessionManager.getInstance().isStudent() || SessionManager.getInstance().isTeacher()) {
                        applicantCombo.setEnabled(false);
                    }
                    updateApprovedDaysBadge();
                } catch (Exception e) {
                    LOGGER.severe("Error loading applicants: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void updateApprovedDaysBadge() {
        String type = (String) applicantTypeCombo.getSelectedItem();
        ApplicantItem item = (ApplicantItem) applicantCombo.getSelectedItem();
        if (type == null || item == null) {
            totalApprovedDaysVal.setText("0 Days");
            return;
        }

        SwingWorker<Long, Void> worker = new SwingWorker<>() {
            @Override
            protected Long doInBackground() {
                return leaveService.getTotalApprovedDays(type, item.id);
            }

            @Override
            protected void done() {
                try {
                    long days = get();
                    totalApprovedDaysVal.setText(days + (days == 1 ? " Day" : " Days"));
                } catch (Exception e) {
                    LOGGER.severe("Error calculating approved days: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void handleApplyLeave() {
        String type = (String) applicantTypeCombo.getSelectedItem();
        ApplicantItem item = (ApplicantItem) applicantCombo.getSelectedItem();
        String fromStr = fromDateField.getText().trim();
        String toStr = toDateField.getText().trim();
        String reason = reasonField.getText().trim();

        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an applicant.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date fromDate = DateUtil.parseDate(fromStr);
        Date toDate = DateUtil.parseDate(toStr);

        if (fromDate == null || toDate == null) {
            JOptionPane.showMessageDialog(this, "Please enter dates in YYYY-MM-DD format.", "Date Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                leaveService.applyLeave(type, item.id, fromDate, toDate, reason);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(LeavePanel.this,
                            "Leave application submitted successfully! It is now PENDING review.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    reasonField.setText("");
                    loadPendingLeaves();
                    loadLeaveHistory();
                    updateApprovedDaysBadge();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(LeavePanel.this, cause.getMessage(), "Submission Rejected", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void loadPendingLeaves() {
        if (!SessionManager.getInstance().isAdmin() && !SessionManager.getInstance().isTeacher()) return;

        SwingWorker<List<LeaveRequest>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<LeaveRequest> doInBackground() {
                return leaveService.getPendingLeavesForReview(SessionManager.getInstance().getCurrentRole());
            }

            @Override
            protected void done() {
                try {
                    List<LeaveRequest> list = get();
                    pendingTableModel.setRowCount(0);
                    for (LeaveRequest r : list) {
                        long days = DateUtil.daysBetween(r.getFromDate(), r.getToDate());
                        pendingTableModel.addRow(new Object[]{
                                r.getId(),
                                r.getApplicantType(),
                                r.getApplicantName(),
                                r.getApplicantCode(),
                                r.getApplicantDetails(),
                                DateUtil.formatDate(r.getFromDate()),
                                DateUtil.formatDate(r.getToDate()),
                                days,
                                r.getReason()
                        });
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading pending leaves: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void handleReviewDecision(String status) {
        int row = pendingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an application to review.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long leaveId = (Long) pendingTableModel.getValueAt(row, 0);
        String reviewer = SessionManager.getInstance().getCurrentUser().getUsername();
        String remarks = reviewRemarksField.getText().trim();

        approveBtn.setEnabled(false);
        rejectBtn.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                leaveService.reviewLeave(leaveId, status, reviewer, remarks);
                return null;
            }

            @Override
            protected void done() {
                approveBtn.setEnabled(true);
                rejectBtn.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(LeavePanel.this,
                            "Leave application marked as " + status + "!", "Reviewed", JOptionPane.INFORMATION_MESSAGE);
                    reviewRemarksField.setText("");
                    loadPendingLeaves();
                    loadLeaveHistory();
                    updateApprovedDaysBadge();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(LeavePanel.this, cause.getMessage(), "Review Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void loadLeaveHistory() {
        String filter = (String) statusFilterCombo.getSelectedItem();

        SwingWorker<List<LeaveRequest>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<LeaveRequest> doInBackground() {
                SessionManager session = SessionManager.getInstance();
                List<LeaveRequest> all;

                if (session.isStudent() && session.getCurrentStudent() != null) {
                    all = leaveService.getApplicantHistory("STUDENT", session.getCurrentStudent().getId());
                } else if (session.isTeacher() && session.getCurrentFaculty() != null && !session.isAdmin()) {
                    all = leaveService.getApplicantHistory("FACULTY", session.getCurrentFaculty().getId());
                } else {
                    all = leaveService.getAllLeaves();
                }

                if (filter != null && !filter.equals("All Statuses")) {
                    return all.stream()
                            .filter(r -> filter.equalsIgnoreCase(r.getStatus()))
                            .toList();
                }
                return all;
            }

            @Override
            protected void done() {
                try {
                    List<LeaveRequest> list = get();
                    historyTableModel.setRowCount(0);
                    for (LeaveRequest r : list) {
                        long days = DateUtil.daysBetween(r.getFromDate(), r.getToDate());
                        historyTableModel.addRow(new Object[]{
                                r.getId(),
                                r.getApplicantType(),
                                r.getApplicantName(),
                                r.getApplicantCode(),
                                DateUtil.formatDate(r.getFromDate()),
                                DateUtil.formatDate(r.getToDate()),
                                days,
                                r.getReason(),
                                r.getStatus(),
                                r.getReviewedBy() != null ? r.getReviewedBy() : "--",
                                r.getReviewRemarks() != null ? r.getReviewRemarks() : "--"
                        });
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading leave history: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}
