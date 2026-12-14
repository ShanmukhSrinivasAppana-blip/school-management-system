package com.school.ui.panels;

import com.school.dao.FacultyDAO;
import com.school.dao.FacultyDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Faculty;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.ModernTextField;
import com.school.ui.components.UIConstants;
import com.school.util.DateUtil;
import com.school.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Management panel for Faculty & Staff CRUD operations, search, and validation.
 */
public class FacultyPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(FacultyPanel.class.getName());

    private final FacultyDAO facultyDAO;

    private ModernTable table;
    private DefaultTableModel tableModel;
    private ModernTextField searchField;
    private JLabel countBadge;

    // Form Components
    private JLabel formTitle;
    private Long selectedFacultyId = null;
    private ModernTextField empCodeField;
    private ModernTextField nameField;
    private JComboBox<String> subjectCombo;
    private ModernTextField qualificationField;
    private ModernTextField phoneField;
    private ModernTextField emailField;
    private ModernTextField joiningDateField;
    private ModernTextField salaryField;

    private ModernButton saveButton;
    private ModernButton clearButton;
    private ModernButton deleteButton;

    public FacultyPanel() {
        this.facultyDAO = new FacultyDAOImpl();
        initComponents();
        refreshFacultyTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIConstants.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Controls Bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // 2. Main Split Area: Left Table & Right Form
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.68);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setDividerSize(8);

        // Left Table View
        JPanel leftPanel = createTablePanel();
        splitPane.setLeftComponent(leftPanel);

        // Right Form View
        JPanel rightPanel = createFormPanel();
        splitPane.setRightComponent(rightPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);

        // Left info
        JPanel leftInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftInfo.setOpaque(false);

        JLabel title = new JLabel("Faculty & Staff Directory");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        countBadge = new JLabel("0 Members");
        countBadge.setFont(UIConstants.FONT_SMALL);
        countBadge.setForeground(UIConstants.COLOR_ACCENT);
        countBadge.setBackground(new Color(204, 251, 241));
        countBadge.setOpaque(true);
        countBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        leftInfo.add(title);
        leftInfo.add(countBadge);
        bar.add(leftInfo, BorderLayout.WEST);

        // Right search & controls
        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);

        searchField = new ModernTextField("Search by name, code, subject, email...", 20);
        searchField.setPreferredSize(new Dimension(280, 36));
        searchField.addActionListener(e -> applyFilter());

        ModernButton searchBtn = new ModernButton("Search", ModernButton.Variant.OUTLINE);
        searchBtn.setPreferredSize(new Dimension(75, 36));
        searchBtn.addActionListener(e -> applyFilter());

        ModernButton refreshBtn = new ModernButton("Refresh", ModernButton.Variant.OUTLINE);
        refreshBtn.setPreferredSize(new Dimension(80, 36));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            refreshFacultyTable();
        });

        rightFilters.add(searchField);
        rightFilters.add(searchBtn);
        rightFilters.add(refreshBtn);

        bar.add(rightFilters, BorderLayout.EAST);
        return bar;
    }

    private JPanel createTablePanel() {
        CardPanel card = new CardPanel(new BorderLayout());
        card.setBorderColor(UIConstants.COLOR_BORDER);

        String[] columns = {"ID", "Emp Code", "Full Name", "Subject", "Qualification", "Phone", "Email", "Salary ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new ModernTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(160);
        table.getColumnModel().getColumn(7).setPreferredWidth(95);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Long facultyId = (Long) table.getValueAt(row, 0);
                    loadFacultyIntoForm(facultyId);
                }
            }
        });

        JScrollPane scrollPane = ModernTable.createModernScrollPane(table);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormPanel() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(360, 0));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        formTitle = new JLabel("Add Faculty Member");
        formTitle.setFont(UIConstants.FONT_HEADER);
        formTitle.setForeground(UIConstants.COLOR_TEXT_PRIMARY);
        headerPanel.add(formTitle, BorderLayout.WEST);
        card.add(headerPanel, BorderLayout.NORTH);

        // Form Fields
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(3, 2, 3, 2);

        int gridY = 0;

        empCodeField = new ModernTextField("e.g. EMP004");
        nameField = new ModernTextField("Full Faculty Name");
        subjectCombo = new JComboBox<>(new String[]{
                "Mathematics", "Science", "English", "Social Studies", "Computer Science",
                "Physics", "Chemistry", "Biology", "Physical Education", "Arts"
        });
        subjectCombo.setEditable(true); // Allow custom departments

        qualificationField = new ModernTextField("e.g. Ph.D, M.Sc, M.Ed");
        phoneField = new ModernTextField("e.g. 9876543210");
        emailField = new ModernTextField("faculty@school.edu");
        joiningDateField = new ModernTextField(DateUtil.formatIsoDate(DateUtil.today()));
        salaryField = new ModernTextField("e.g. 55000.00");

        addFormField(fieldsPanel, gbc, gridY++, "Employee Code *", empCodeField);
        addFormField(fieldsPanel, gbc, gridY++, "Full Name *", nameField);
        addFormField(fieldsPanel, gbc, gridY++, "Subject / Department *", subjectCombo);
        addFormField(fieldsPanel, gbc, gridY++, "Qualification *", qualificationField);
        addFormField(fieldsPanel, gbc, gridY++, "Phone Number *", phoneField);
        addFormField(fieldsPanel, gbc, gridY++, "Email Address *", emailField);
        addFormField(fieldsPanel, gbc, gridY++, "Joining Date (YYYY-MM-DD) *", joiningDateField);
        addFormField(fieldsPanel, gbc, gridY++, "Monthly Salary ($) *", salaryField);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        card.add(formScroll, BorderLayout.CENTER);

        // Buttons
        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonBar.setOpaque(false);

        clearButton = new ModernButton("Clear", ModernButton.Variant.OUTLINE);
        clearButton.setPreferredSize(new Dimension(75, 34));
        clearButton.addActionListener(e -> clearForm());

        deleteButton = new ModernButton("Delete", ModernButton.Variant.DANGER);
        deleteButton.setPreferredSize(new Dimension(80, 34));
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> handleDeleteFaculty());

        saveButton = new ModernButton("Save Faculty", ModernButton.Variant.PRIMARY);
        saveButton.setPreferredSize(new Dimension(115, 34));
        saveButton.addActionListener(e -> handleSaveFaculty());

        buttonBar.add(clearButton);
        buttonBar.add(deleteButton);
        buttonBar.add(saveButton);
        card.add(buttonBar, BorderLayout.SOUTH);

        return card;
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

    public void refreshFacultyTable() {
        SwingWorker<List<Faculty>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Faculty> doInBackground() {
                return facultyDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    List<Faculty> list = get();
                    populateTable(list);
                } catch (Exception e) {
                    LOGGER.severe("Error refreshing faculty: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String query = searchField.getText().trim();
        SwingWorker<List<Faculty>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Faculty> doInBackground() {
                return query.isEmpty() ? facultyDAO.findAll() : facultyDAO.search(query);
            }

            @Override
            protected void done() {
                try {
                    List<Faculty> list = get();
                    populateTable(list);
                } catch (Exception e) {
                    LOGGER.severe("Error searching faculty: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Faculty> facultyList) {
        tableModel.setRowCount(0);
        for (Faculty f : facultyList) {
            tableModel.addRow(new Object[]{
                    f.getId(),
                    f.getEmpCode(),
                    f.getName(),
                    f.getSubject(),
                    f.getQualification(),
                    f.getPhone(),
                    f.getEmail(),
                    "$" + f.getSalary().toPlainString()
            });
        }
        countBadge.setText(facultyList.size() + " Members");
    }

    private void loadFacultyIntoForm(Long facultyId) {
        SwingWorker<Optional<Faculty>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<Faculty> doInBackground() {
                return facultyDAO.findById(facultyId);
            }

            @Override
            protected void done() {
                try {
                    Optional<Faculty> opt = get();
                    if (opt.isPresent()) {
                        Faculty f = opt.get();
                        selectedFacultyId = f.getId();
                        formTitle.setText("Edit Faculty (" + f.getEmpCode() + ")");
                        empCodeField.setText(f.getEmpCode());
                        nameField.setText(f.getName());
                        subjectCombo.setSelectedItem(f.getSubject());
                        qualificationField.setText(f.getQualification());
                        phoneField.setText(f.getPhone());
                        emailField.setText(f.getEmail());
                        joiningDateField.setText(DateUtil.formatIsoDate(f.getJoiningDate()));
                        salaryField.setText(f.getSalary().toPlainString());

                        deleteButton.setEnabled(true);
                        saveButton.setText("Update Faculty");
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading faculty details: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        selectedFacultyId = null;
        formTitle.setText("Add Faculty Member");
        empCodeField.setText("");
        nameField.setText("");
        subjectCombo.setSelectedIndex(0);
        qualificationField.setText("");
        phoneField.setText("");
        emailField.setText("");
        joiningDateField.setText(DateUtil.formatIsoDate(DateUtil.today()));
        salaryField.setText("");

        table.clearSelection();
        deleteButton.setEnabled(false);
        saveButton.setText("Save Faculty");
    }

    private void handleSaveFaculty() {
        try {
            String empCode = empCodeField.getText().trim();
            String name = nameField.getText().trim();
            String subject = (String) subjectCombo.getSelectedItem();
            String qualification = qualificationField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String joiningDateStr = joiningDateField.getText().trim();
            String salaryStr = salaryField.getText().trim();

            // Validation
            Validator.validateEmpCode(empCode);
            Validator.requireNonEmpty(name, "Full Name");
            Validator.requireNonEmpty(subject, "Subject Specialization");
            Validator.requireNonEmpty(qualification, "Qualification");
            Validator.validatePhone(phone);
            Validator.validateEmail(email);

            Date joiningDate = DateUtil.parseDate(joiningDateStr);
            if (joiningDate == null) {
                throw new ValidationException("Joining date format is invalid. Use YYYY-MM-DD.");
            }

            BigDecimal salary;
            try {
                salary = new BigDecimal(salaryStr);
                Validator.validateNonNegativeAmount(salary, "Salary");
            } catch (NumberFormatException e) {
                throw new ValidationException("Salary must be a valid numeric amount.");
            }

            Faculty faculty = new Faculty(empCode, name, subject, qualification, phone, email, joiningDate, salary);

            saveButton.setEnabled(false);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    if (selectedFacultyId == null) {
                        facultyDAO.save(faculty);
                    } else {
                        faculty.setId(selectedFacultyId);
                        facultyDAO.update(faculty);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    saveButton.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(FacultyPanel.this,
                                selectedFacultyId == null ? "Faculty member successfully added!" : "Faculty details updated!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshFacultyTable();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        JOptionPane.showMessageDialog(FacultyPanel.this,
                                cause.getMessage(), "Error Saving Faculty", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();

        } catch (ValidationException ve) {
            JOptionPane.showMessageDialog(this, ve.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteFaculty() {
        if (selectedFacultyId == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete faculty member: " + nameField.getText() + " (" + empCodeField.getText() + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            deleteButton.setEnabled(false);
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    facultyDAO.delete(selectedFacultyId);
                    return null;
                }

                @Override
                protected void done() {
                    deleteButton.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(FacultyPanel.this,
                                "Faculty member removed successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshFacultyTable();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        JOptionPane.showMessageDialog(FacultyPanel.this,
                                cause.getMessage(), "Error Deleting Faculty", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
}
