package com.school.ui.panels;

import com.school.dao.FeeDAO;
import com.school.dao.FeeDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.FeePayment;
import com.school.model.FeeStructure;
import com.school.model.Role;
import com.school.model.Student;
import com.school.service.FeeService;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.ModernTextField;
import com.school.ui.components.UIConstants;
import com.school.util.DateUtil;
import com.school.util.ReceiptPrinter;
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
import javax.swing.SwingConstants;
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
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Fee Management Panel supporting payment recording, receipt printing,
 * history tracking, and fee structure configuration.
 */
public class FeePanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(FeePanel.class.getName());

    private final FeeService feeService;
    private final StudentDAO studentDAO;

    private JTabbedPane tabbedPane;

    // Tab 1: Payment Record
    private JComboBox<String> payClassCombo;
    private JComboBox<StudentItem> payStudentCombo;
    private JComboBox<FeeStructureItem> payStructureCombo;
    private ModernTextField payAmountField;
    private JComboBox<String> payModeCombo;
    private ModernTextField payDateField;
    private ModernTextField payRemarksField;
    private JLabel pendingDuesVal;
    private JLabel totalPaidVal;

    // Tab 2: Payment History
    private ModernTable historyTable;
    private DefaultTableModel historyTableModel;
    private ModernTextField searchHistoryField;
    private List<FeePayment> currentPaymentsList = new ArrayList<>();

    // Tab 3: Structure Configuration
    private ModernTable structureTable;
    private DefaultTableModel structureTableModel;
    private JComboBox<String> structClassCombo;
    private ModernTextField structTypeField;
    private ModernTextField structAmountField;
    private ModernTextField structDueDateField;

    public static class StudentItem {
        final Long id;
        final String name;
        final String rollNo;
        final String className;

        public StudentItem(Long id, String name, String rollNo, String className) {
            this.id = id;
            this.name = name;
            this.rollNo = rollNo;
            this.className = className;
        }

        @Override
        public String toString() {
            return rollNo + " - " + name + " (" + className + ")";
        }
    }

    public static class FeeStructureItem {
        final Long id;
        final String type;
        final BigDecimal amount;

        public FeeStructureItem(Long id, String type, BigDecimal amount) {
            this.id = id;
            this.type = type;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return type + " ($" + amount.toPlainString() + ")";
        }
    }

    public FeePanel() {
        this.feeService = new FeeService();
        this.studentDAO = new StudentDAOImpl();

        initComponents();
        loadInitialData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.COLOR_BACKGROUND);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.FONT_HEADER);
        tabbedPane.setBackground(UIConstants.COLOR_SURFACE);

        // Tab 1: Record Fee Payment
        JPanel recordTab = createRecordPaymentTab();
        tabbedPane.addTab("💳  Record Fee Payment", recordTab);

        // Tab 2: Payment History & Receipts
        JPanel historyTab = createHistoryTab();
        tabbedPane.addTab("📜  Payment History & Receipts", historyTab);

        // Tab 3: Fee Structure Configuration (Admin Only)
        if (SessionManager.getInstance().isAdmin()) {
            JPanel structureTab = createStructureTab();
            tabbedPane.addTab("⚙️  Fee Structures", structureTab);
        }

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createRecordPaymentTab() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);

        // Left Form
        CardPanel formCard = new CardPanel(new BorderLayout(0, 14));
        formCard.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel formHeading = new JLabel("Record Student Fee Payment");
        formHeading.setFont(UIConstants.FONT_TITLE);
        formHeading.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        formCard.add(formHeading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 2, 4, 2);

        int y = 0;

        payClassCombo = new JComboBox<>();
        payClassCombo.addActionListener(e -> onPayClassChanged());

        payStudentCombo = new JComboBox<>();
        payStudentCombo.addActionListener(e -> onPayStudentChanged());

        payStructureCombo = new JComboBox<>();
        payStructureCombo.addActionListener(e -> onPayStructureChanged());

        payAmountField = new ModernTextField("0.00");
        payModeCombo = new JComboBox<>(new String[]{"ONLINE", "CASH", "CARD", "CHEQUE"});
        payDateField = new ModernTextField(DateUtil.formatIsoDate(DateUtil.today()));
        payRemarksField = new ModernTextField("e.g. Term 1 Tuition Fee Paid");

        addFormField(fields, gbc, y++, "Step 1: Select Class *", payClassCombo);
        addFormField(fields, gbc, y++, "Step 2: Select Student *", payStudentCombo);
        addFormField(fields, gbc, y++, "Step 3: Fee Component *", payStructureCombo);
        addFormField(fields, gbc, y++, "Step 4: Payment Amount ($) *", payAmountField);
        addFormField(fields, gbc, y++, "Payment Mode *", payModeCombo);
        addFormField(fields, gbc, y++, "Payment Date (YYYY-MM-DD) *", payDateField);
        addFormField(fields, gbc, y++, "Remarks / Transaction Ref", payRemarksField);

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formCard.add(formScroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnBar.setOpaque(false);

        ModernButton payOnlyBtn = new ModernButton("Save Payment", ModernButton.Variant.PRIMARY);
        payOnlyBtn.setPreferredSize(new Dimension(130, 36));
        payOnlyBtn.addActionListener(e -> handleRecordPayment(false));

        ModernButton payAndPrintBtn = new ModernButton("🖨️ Pay & Print Receipt", ModernButton.Variant.SUCCESS);
        payAndPrintBtn.setPreferredSize(new Dimension(180, 36));
        payAndPrintBtn.addActionListener(e -> handleRecordPayment(true));

        btnBar.add(payOnlyBtn);
        btnBar.add(payAndPrintBtn);
        formCard.add(btnBar, BorderLayout.SOUTH);

        // Right Dues & Status Card
        JPanel rightContainer = new JPanel(new BorderLayout(0, 16));
        rightContainer.setOpaque(false);
        rightContainer.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        CardPanel duesCard = new CardPanel(new BorderLayout(0, 14));
        duesCard.setBackgroundColor(new Color(248, 250, 252));
        duesCard.setBorderColor(UIConstants.COLOR_PRIMARY);

        JLabel duesTitle = new JLabel("Student Fee Account Status");
        duesTitle.setFont(UIConstants.FONT_HEADER);
        duesTitle.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        duesCard.add(duesTitle, BorderLayout.NORTH);

        JPanel duesContent = new JPanel(new GridLayout(2, 1, 10, 14));
        duesContent.setOpaque(false);

        // Pending dues box
        JPanel pBox = new JPanel(new BorderLayout());
        pBox.setBackground(UIConstants.COLOR_WARNING_BG);
        pBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel pLbl = new JLabel("NET OUTSTANDING DUES");
        pLbl.setFont(UIConstants.FONT_SMALL);
        pLbl.setForeground(new Color(180, 83, 9));
        pendingDuesVal = new JLabel("$0.00");
        pendingDuesVal.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 26));
        pendingDuesVal.setForeground(new Color(180, 83, 9));
        pBox.add(pLbl, BorderLayout.NORTH);
        pBox.add(pendingDuesVal, BorderLayout.CENTER);

        // Total paid box
        JPanel tBox = new JPanel(new BorderLayout());
        tBox.setBackground(UIConstants.COLOR_SUCCESS_BG);
        tBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel tLbl = new JLabel("TOTAL PAID TO DATE");
        tLbl.setFont(UIConstants.FONT_SMALL);
        tLbl.setForeground(new Color(4, 120, 87));
        totalPaidVal = new JLabel("$0.00");
        totalPaidVal.setFont(new Font(UIConstants.FONT_FAMILY, Font.BOLD, 26));
        totalPaidVal.setForeground(new Color(4, 120, 87));
        tBox.add(tLbl, BorderLayout.NORTH);
        tBox.add(totalPaidVal, BorderLayout.CENTER);

        duesContent.add(pBox);
        duesContent.add(tBox);
        duesCard.add(duesContent, BorderLayout.CENTER);

        rightContainer.add(duesCard, BorderLayout.NORTH);

        split.setLeftComponent(formCard);
        split.setRightComponent(rightContainer);
        root.add(split, BorderLayout.CENTER);

        return root;
    }

    private JPanel createHistoryTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Search Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel hTitle = new JLabel("Payment Transactions & Receipts");
        hTitle.setFont(UIConstants.FONT_TITLE);
        topBar.add(hTitle, BorderLayout.WEST);

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightSearch.setOpaque(false);

        searchHistoryField = new ModernTextField("Search receipt no, student name...", 20);
        searchHistoryField.setPreferredSize(new Dimension(280, 36));
        searchHistoryField.addActionListener(e -> filterPaymentHistory());

        ModernButton searchBtn = new ModernButton("Search", ModernButton.Variant.OUTLINE);
        searchBtn.setPreferredSize(new Dimension(75, 36));
        searchBtn.addActionListener(e -> filterPaymentHistory());

        ModernButton refreshBtn = new ModernButton("Refresh", ModernButton.Variant.OUTLINE);
        refreshBtn.setPreferredSize(new Dimension(80, 36));
        refreshBtn.addActionListener(e -> {
            searchHistoryField.setText("");
            loadPaymentHistory();
        });

        rightSearch.add(searchHistoryField);
        rightSearch.add(searchBtn);
        rightSearch.add(refreshBtn);
        topBar.add(rightSearch, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Center Table
        CardPanel card = new CardPanel(new BorderLayout(0, 10));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        String[] cols = {"Receipt No", "Student Name", "Roll No", "Class", "Fee Type", "Amount Paid", "Date", "Mode"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        historyTable = new ModernTable(historyTableModel);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(85);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(7).setPreferredWidth(80);

        JScrollPane scroll = ModernTable.createModernScrollPane(historyTable);
        card.add(scroll, BorderLayout.CENTER);

        // Bottom Action to print selected receipt
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        bottomBar.setOpaque(false);

        ModernButton printSelectedBtn = new ModernButton("🖨️  Print / Preview Selected Receipt", ModernButton.Variant.PRIMARY);
        printSelectedBtn.setPreferredSize(new Dimension(260, 36));
        printSelectedBtn.addActionListener(e -> handlePrintSelectedReceipt());

        bottomBar.add(printSelectedBtn);
        card.add(bottomBar, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private JPanel createStructureTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UIConstants.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        split.setOpaque(false);

        // Left Table
        CardPanel leftCard = new CardPanel(new BorderLayout());
        leftCard.setBorderColor(UIConstants.COLOR_BORDER);

        String[] cols = {"ID", "Class", "Fee Type", "Scheduled Amount", "Due Date"};
        structureTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        structureTable = new ModernTable(structureTableModel);
        leftCard.add(ModernTable.createModernScrollPane(structureTable), BorderLayout.CENTER);
        split.setLeftComponent(leftCard);

        // Right Add Form
        CardPanel formCard = new CardPanel(new BorderLayout(0, 12));
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel title = new JLabel("Configure Fee Component");
        title.setFont(UIConstants.FONT_HEADER);
        formCard.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 2, 4, 2);

        int y = 0;
        structClassCombo = new JComboBox<>(new String[]{"Class 10", "Class 9", "Class 8", "Class 7"});
        structTypeField = new ModernTextField("e.g. Science Lab Fee");
        structAmountField = new ModernTextField("e.g. 3500.00");
        structDueDateField = new ModernTextField(DateUtil.formatIsoDate(DateUtil.today()));

        addFormField(fields, gbc, y++, "Class *", structClassCombo);
        addFormField(fields, gbc, y++, "Fee Component Name *", structTypeField);
        addFormField(fields, gbc, y++, "Amount ($) *", structAmountField);
        addFormField(fields, gbc, y++, "Due Date (YYYY-MM-DD) *", structDueDateField);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBar.setOpaque(false);
        ModernButton saveStructBtn = new ModernButton("Add Fee Component", ModernButton.Variant.PRIMARY);
        saveStructBtn.setPreferredSize(new Dimension(170, 36));
        saveStructBtn.addActionListener(e -> handleAddFeeStructure());
        btnBar.add(saveStructBtn);

        formCard.add(btnBar, BorderLayout.SOUTH);
        split.setRightComponent(formCard);

        root.add(split, BorderLayout.CENTER);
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
        // Load classes
        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                return studentDAO.getAllClasses();
            }

            @Override
            protected void done() {
                try {
                    List<String> classes = get();
                    payClassCombo.removeAllItems();
                    for (String c : classes) {
                        payClassCombo.addItem(c);
                    }
                    if (payClassCombo.getItemCount() > 0) {
                        onPayClassChanged();
                    }
                    loadPaymentHistory();
                    loadFeeStructuresTable();
                } catch (Exception e) {
                    LOGGER.severe("Error initializing fee panel: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onPayClassChanged() {
        String selectedClass = (String) payClassCombo.getSelectedItem();
        if (selectedClass == null) return;

        SwingWorker<ClassFeeData, Void> worker = new SwingWorker<>() {
            @Override
            protected ClassFeeData doInBackground() {
                List<Student> students = studentDAO.findByClass(selectedClass);
                List<FeeStructure> structures = feeService.getFeeStructuresForClass(selectedClass);
                return new ClassFeeData(students, structures);
            }

            @Override
            protected void done() {
                try {
                    ClassFeeData data = get();
                    payStudentCombo.removeAllItems();
                    for (Student s : data.students) {
                        payStudentCombo.addItem(new StudentItem(s.getId(), s.getName(), s.getRollNo(), s.getClassName()));
                    }

                    payStructureCombo.removeAllItems();
                    for (FeeStructure fs : data.structures) {
                        payStructureCombo.addItem(new FeeStructureItem(fs.getId(), fs.getFeeType(), fs.getAmount()));
                    }

                    onPayStudentChanged();
                } catch (Exception e) {
                    LOGGER.severe("Error updating class fee data: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onPayStudentChanged() {
        StudentItem student = (StudentItem) payStudentCombo.getSelectedItem();
        if (student == null) {
            pendingDuesVal.setText("$0.00");
            totalPaidVal.setText("$0.00");
            return;
        }

        SwingWorker<StudentFeeMetrics, Void> worker = new SwingWorker<>() {
            @Override
            protected StudentFeeMetrics doInBackground() {
                BigDecimal pending = feeService.getPendingDues(student.id, student.className);
                List<FeePayment> payments = feeService.getPaymentsForStudent(student.id);
                BigDecimal totalPaid = BigDecimal.ZERO;
                for (FeePayment p : payments) {
                    totalPaid = totalPaid.add(p.getAmountPaid());
                }
                return new StudentFeeMetrics(pending, totalPaid);
            }

            @Override
            protected void done() {
                try {
                    StudentFeeMetrics metrics = get();
                    pendingDuesVal.setText("$" + metrics.pendingDues.toPlainString());
                    totalPaidVal.setText("$" + metrics.totalPaid.toPlainString());
                } catch (Exception e) {
                    LOGGER.severe("Error loading student dues: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onPayStructureChanged() {
        FeeStructureItem item = (FeeStructureItem) payStructureCombo.getSelectedItem();
        if (item != null) {
            payAmountField.setText(item.amount.toPlainString());
        }
    }

    private void handleRecordPayment(boolean openReceiptPreview) {
        StudentItem student = (StudentItem) payStudentCombo.getSelectedItem();
        FeeStructureItem structure = (FeeStructureItem) payStructureCombo.getSelectedItem();
        String amountStr = payAmountField.getText().trim();
        String mode = (String) payModeCombo.getSelectedItem();
        String dateStr = payDateField.getText().trim();
        String remarks = payRemarksField.getText().trim();

        if (student == null || structure == null) {
            JOptionPane.showMessageDialog(this, "Please select student and fee component.", "Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Payment amount must be greater than zero.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Date payDate = DateUtil.parseDate(dateStr);
        if (payDate == null) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Date Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SwingWorker<FeePayment, Void> worker = new SwingWorker<>() {
            @Override
            protected FeePayment doInBackground() {
                return feeService.processPayment(student.id, structure.id, amount, payDate, mode, remarks);
            }

            @Override
            protected void done() {
                try {
                    FeePayment processed = get();
                    JOptionPane.showMessageDialog(FeePanel.this,
                            "Fee payment recorded successfully!\nReceipt No: " + processed.getReceiptNo() + "\nAmount: $" + processed.getAmountPaid(),
                            "Payment Successful", JOptionPane.INFORMATION_MESSAGE);

                    onPayStudentChanged();
                    loadPaymentHistory();

                    if (openReceiptPreview) {
                        ReceiptPrinter.showReceiptPreview(FeePanel.this, processed);
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(FeePanel.this, cause.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void loadPaymentHistory() {
        SwingWorker<List<FeePayment>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<FeePayment> doInBackground() {
                SessionManager session = SessionManager.getInstance();
                if (session.isStudent() && session.getCurrentStudent() != null) {
                    return feeService.getPaymentsForStudent(session.getCurrentStudent().getId());
                }
                return feeService.getAllPayments();
            }

            @Override
            protected void done() {
                try {
                    currentPaymentsList = get();
                    populateHistoryTable(currentPaymentsList);
                } catch (Exception e) {
                    LOGGER.severe("Error loading fee payments history: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void filterPaymentHistory() {
        String query = searchHistoryField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            populateHistoryTable(currentPaymentsList);
            return;
        }

        List<FeePayment> filtered = currentPaymentsList.stream()
                .filter(p -> (p.getReceiptNo() != null && p.getReceiptNo().toLowerCase().contains(query))
                        || (p.getStudentName() != null && p.getStudentName().toLowerCase().contains(query))
                        || (p.getRollNo() != null && p.getRollNo().toLowerCase().contains(query)))
                .toList();
        populateHistoryTable(filtered);
    }

    private void populateHistoryTable(List<FeePayment> list) {
        historyTableModel.setRowCount(0);
        for (FeePayment p : list) {
            historyTableModel.addRow(new Object[]{
                    p.getReceiptNo(),
                    p.getStudentName(),
                    p.getRollNo(),
                    p.getClassName(),
                    p.getFeeType(),
                    "$" + p.getAmountPaid().toPlainString(),
                    DateUtil.formatDate(p.getPaymentDate()),
                    p.getPaymentMode()
            });
        }
    }

    private void handlePrintSelectedReceipt() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment from the table to print receipt.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String receiptNo = (String) historyTableModel.getValueAt(row, 0);
        FeeDAO feeDAO = new FeeDAOImpl();
        SwingWorker<Optional<FeePayment>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<FeePayment> doInBackground() {
                return feeDAO.getPaymentByReceiptNo(receiptNo);
            }

            @Override
            protected void done() {
                try {
                    Optional<FeePayment> opt = get();
                    if (opt.isPresent()) {
                        ReceiptPrinter.showReceiptPreview(FeePanel.this, opt.get());
                    } else {
                        JOptionPane.showMessageDialog(FeePanel.this, "Receipt not found in database.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading receipt for printing: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadFeeStructuresTable() {
        if (!SessionManager.getInstance().isAdmin()) return;

        SwingWorker<List<FeeStructure>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<FeeStructure> doInBackground() {
                return feeService.getAllFeeStructures();
            }

            @Override
            protected void done() {
                try {
                    List<FeeStructure> list = get();
                    structureTableModel.setRowCount(0);
                    for (FeeStructure fs : list) {
                        structureTableModel.addRow(new Object[]{
                                fs.getId(),
                                fs.getClassName(),
                                fs.getFeeType(),
                                "$" + fs.getAmount().toPlainString(),
                                DateUtil.formatDate(fs.getDueDate())
                        });
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading fee structures: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void handleAddFeeStructure() {
        try {
            String className = (String) structClassCombo.getSelectedItem();
            String type = structTypeField.getText().trim();
            String amountStr = structAmountField.getText().trim();
            String dueDateStr = structDueDateField.getText().trim();

            BigDecimal amount = new BigDecimal(amountStr);
            Date dueDate = DateUtil.parseDate(dueDateStr);

            FeeStructure fs = new FeeStructure(className, type, amount, dueDate);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    feeService.saveFeeStructure(fs);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(FeePanel.this, "Fee component added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        structTypeField.setText("");
                        structAmountField.setText("");
                        loadFeeStructuresTable();
                        onPayClassChanged(); // refresh dropdown
                    } catch (Exception e) {
                        Throwable cause = e.getCause() != null ? e.getCause() : e;
                        JOptionPane.showMessageDialog(FeePanel.this, cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static class ClassFeeData {
        final List<Student> students;
        final List<FeeStructure> structures;

        ClassFeeData(List<Student> students, List<FeeStructure> structures) {
            this.students = students;
            this.structures = structures;
        }
    }

    private static class StudentFeeMetrics {
        final BigDecimal pendingDues;
        final BigDecimal totalPaid;

        StudentFeeMetrics(BigDecimal pendingDues, BigDecimal totalPaid) {
            this.pendingDues = pendingDues;
            this.totalPaid = totalPaid;
        }
    }
}
