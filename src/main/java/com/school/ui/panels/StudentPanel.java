package com.school.ui.panels;

import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Student;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.ModernTextField;
import com.school.ui.components.UIConstants;
import com.school.util.DateUtil;
import com.school.util.SessionManager;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Management panel for Student CRUD operations, filtering, and search.
 */
public class StudentPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(StudentPanel.class.getName());

    private final StudentDAO studentDAO;
    private final boolean isReadOnly;

    private ModernTable table;
    private DefaultTableModel tableModel;
    private ModernTextField searchField;
    private JComboBox<String> classFilterCombo;
    private JLabel countBadge;

    // Form Components
    private JLabel formTitle;
    private Long selectedStudentId = null;
    private ModernTextField rollNoField;
    private ModernTextField nameField;
    private JComboBox<String> classCombo;
    private ModernTextField sectionField;
    private JComboBox<String> genderCombo;
    private ModernTextField dobField;
    private ModernTextField guardianField;
    private ModernTextField phoneField;
    private ModernTextField emailField;
    private ModernTextField addressField;
    private ModernTextField admissionDateField;

    private ModernButton saveButton;
    private ModernButton clearButton;
    private ModernButton deleteButton;

    public StudentPanel() {
        this.studentDAO = new StudentDAOImpl();
        this.isReadOnly = SessionManager.getInstance().isTeacher();
        initComponents();
        loadClassFilterOptions();
        refreshStudentTable();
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

        JLabel title = new JLabel("Students Directory");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        countBadge = new JLabel("0 Students");
        countBadge.setFont(UIConstants.FONT_SMALL);
        countBadge.setForeground(UIConstants.COLOR_PRIMARY);
        countBadge.setBackground(UIConstants.COLOR_INFO_BG);
        countBadge.setOpaque(true);
        countBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        leftInfo.add(title);
        leftInfo.add(countBadge);
        bar.add(leftInfo, BorderLayout.WEST);

        // Right filters
        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);

        classFilterCombo = new JComboBox<>(new String[]{"All Classes"});
        classFilterCombo.setFont(UIConstants.FONT_REGULAR);
        classFilterCombo.setPreferredSize(new Dimension(140, 36));
        classFilterCombo.addActionListener(e -> applyFilter());

        searchField = new ModernTextField("Search by name, roll no, email...", 18);
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.addActionListener(e -> applyFilter());

        ModernButton searchBtn = new ModernButton("Search", ModernButton.Variant.OUTLINE);
        searchBtn.setPreferredSize(new Dimension(75, 36));
        searchBtn.addActionListener(e -> applyFilter());

        ModernButton refreshBtn = new ModernButton("Refresh", ModernButton.Variant.OUTLINE);
        refreshBtn.setPreferredSize(new Dimension(80, 36));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            classFilterCombo.setSelectedIndex(0);
            refreshStudentTable();
        });

        rightFilters.add(classFilterCombo);
        rightFilters.add(searchField);
        rightFilters.add(searchBtn);
        rightFilters.add(refreshBtn);

        bar.add(rightFilters, BorderLayout.EAST);
        return bar;
    }

    private JPanel createTablePanel() {
        CardPanel card = new CardPanel(new BorderLayout());
        card.setBorderColor(UIConstants.COLOR_BORDER);

        String[] columns = {"ID", "Roll No", "Full Name", "Class", "Sec", "Gender", "Phone", "Email"};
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
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(45);
        table.getColumnModel().getColumn(5).setPreferredWidth(75);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(160);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Long studentId = (Long) table.getValueAt(row, 0);
                    loadStudentIntoForm(studentId);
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
        formTitle = new JLabel("Enroll New Student");
        formTitle.setFont(UIConstants.FONT_HEADER);
        formTitle.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        if (isReadOnly) {
            JLabel readOnlyBadge = new JLabel("READ-ONLY");
            readOnlyBadge.setFont(UIConstants.FONT_SMALL);
            readOnlyBadge.setForeground(UIConstants.COLOR_WARNING);
            headerPanel.add(readOnlyBadge, BorderLayout.EAST);
        }

        headerPanel.add(formTitle, BorderLayout.WEST);
        card.add(headerPanel, BorderLayout.NORTH);

        // Form Fields (GridBagLayout inside scroll pane)
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(3, 2, 3, 2);

        int gridY = 0;

        rollNoField = new ModernTextField("e.g. R1001");
        nameField = new ModernTextField("Full Student Name");
        classCombo = new JComboBox<>(new String[]{"Class 10", "Class 9", "Class 8", "Class 7", "Class 6"});
        sectionField = new ModernTextField("A");
        genderCombo = new JComboBox<>(new String[]{"MALE", "FEMALE", "OTHER"});
        dobField = new ModernTextField("YYYY-MM-DD (e.g. 2008-05-14)");
        guardianField = new ModernTextField("Guardian Name");
        phoneField = new ModernTextField("e.g. 9876543210");
        emailField = new ModernTextField("student@school.edu");
        addressField = new ModernTextField("Residential Address");
        admissionDateField = new ModernTextField(DateUtil.formatIsoDate(DateUtil.today()));

        addFormField(fieldsPanel, gbc, gridY++, "Roll Number *", rollNoField);
        addFormField(fieldsPanel, gbc, gridY++, "Full Name *", nameField);

        // Class & Section side by side
        JPanel classSecPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        classSecPanel.setOpaque(false);
        classSecPanel.add(classCombo);
        classSecPanel.add(sectionField);
        addFormField(fieldsPanel, gbc, gridY++, "Class & Section *", classSecPanel);

        addFormField(fieldsPanel, gbc, gridY++, "Gender *", genderCombo);
        addFormField(fieldsPanel, gbc, gridY++, "Date of Birth (YYYY-MM-DD) *", dobField);
        addFormField(fieldsPanel, gbc, gridY++, "Guardian Name *", guardianField);
        addFormField(fieldsPanel, gbc, gridY++, "Phone Number *", phoneField);
        addFormField(fieldsPanel, gbc, gridY++, "Email Address *", emailField);
        addFormField(fieldsPanel, gbc, gridY++, "Address *", addressField);
        addFormField(fieldsPanel, gbc, gridY++, "Admission Date (YYYY-MM-DD) *", admissionDateField);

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
        deleteButton.addActionListener(e -> handleDeleteStudent());

        saveButton = new ModernButton("Save Student", ModernButton.Variant.PRIMARY);
        saveButton.setPreferredSize(new Dimension(115, 34));
        saveButton.addActionListener(e -> handleSaveStudent());

        if (isReadOnly) {
            saveButton.setEnabled(false);
            deleteButton.setEnabled(false);
        }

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

    private void loadClassFilterOptions() {
        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                return studentDAO.getAllClasses();
            }

            @Override
            protected void done() {
                try {
                    List<String> classes = get();
                    classFilterCombo.removeAllItems();
                    classFilterCombo.addItem("All Classes");
                    for (String c : classes) {
                        classFilterCombo.addItem(c);
                    }
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }

    public void refreshStudentTable() {
        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                return studentDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    populateTable(students);
                } catch (Exception e) {
                    LOGGER.severe("Error refreshing students: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String query = searchField.getText().trim();
        String selectedClass = (String) classFilterCombo.getSelectedItem();

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                if (!query.isEmpty()) {
                    List<Student> results = studentDAO.search(query);
                    if (selectedClass != null && !selectedClass.equals("All Classes")) {
                        return results.stream()
                                .filter(s -> selectedClass.equalsIgnoreCase(s.getClassName()))
                                .toList();
                    }
                    return results;
                } else if (selectedClass != null && !selectedClass.equals("All Classes")) {
                    return studentDAO.findByClass(selectedClass);
                } else {
                    return studentDAO.findAll();
                }
            }

            @Override
            protected void done() {
                try {
                    List<Student> results = get();
                    populateTable(results);
                } catch (Exception e) {
                    LOGGER.severe("Error applying filter: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getRollNo(),
                    s.getName(),
                    s.getClassName(),
                    s.getSection(),
                    s.getGender(),
                    s.getPhone(),
                    s.getEmail()
            });
        }
        countBadge.setText(students.size() + " Students");
    }

    private void loadStudentIntoForm(Long studentId) {
        SwingWorker<Optional<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<Student> doInBackground() {
                return studentDAO.findById(studentId);
            }

            @Override
            protected void done() {
                try {
                    Optional<Student> opt = get();
                    if (opt.isPresent()) {
                        Student s = opt.get();
                        selectedStudentId = s.getId();
                        formTitle.setText("Edit Student (" + s.getRollNo() + ")");
                        rollNoField.setText(s.getRollNo());
                        nameField.setText(s.getName());
                        classCombo.setSelectedItem(s.getClassName());
                        sectionField.setText(s.getSection());
                        genderCombo.setSelectedItem(s.getGender());
                        dobField.setText(DateUtil.formatIsoDate(s.getDob()));
                        guardianField.setText(s.getGuardianName());
                        phoneField.setText(s.getPhone());
                        emailField.setText(s.getEmail());
                        addressField.setText(s.getAddress());
                        admissionDateField.setText(DateUtil.formatIsoDate(s.getAdmissionDate()));

                        if (!isReadOnly) {
                            deleteButton.setEnabled(true);
                            saveButton.setText("Update Student");
                        }
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading student details: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        selectedStudentId = null;
        formTitle.setText("Enroll New Student");
        rollNoField.setText("");
        nameField.setText("");
        classCombo.setSelectedIndex(0);
        sectionField.setText("A");
        genderCombo.setSelectedIndex(0);
        dobField.setText("");
        guardianField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        admissionDateField.setText(DateUtil.formatIsoDate(DateUtil.today()));

        table.clearSelection();
        deleteButton.setEnabled(false);
        saveButton.setText("Save Student");
    }

    private void handleSaveStudent() {
        if (isReadOnly) return;

        try {
            String rollNo = rollNoField.getText().trim();
            String name = nameField.getText().trim();
            String className = (String) classCombo.getSelectedItem();
            String section = sectionField.getText().trim();
            String gender = (String) genderCombo.getSelectedItem();
            String dobStr = dobField.getText().trim();
            String guardian = guardianField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String address = addressField.getText().trim();
            String admissionStr = admissionDateField.getText().trim();

            // Validation
            Validator.validateRollNo(rollNo);
            Validator.requireNonEmpty(name, "Full Name");
            Validator.requireNonEmpty(className, "Class");
            Validator.requireNonEmpty(section, "Section");
            Validator.validatePhone(phone);
            Validator.validateEmail(email);
            Validator.requireNonEmpty(guardian, "Guardian Name");
            Validator.requireNonEmpty(address, "Address");

            Date dob = DateUtil.parseDate(dobStr);
            if (dob == null) {
                throw new ValidationException("Date of birth format is invalid. Use YYYY-MM-DD.");
            }
            Date admissionDate = DateUtil.parseDate(admissionStr);
            if (admissionDate == null) {
                throw new ValidationException("Admission date format is invalid. Use YYYY-MM-DD.");
            }

            Student student = new Student(rollNo, name, dob, gender, className, section, guardian, phone, email, address, admissionDate);

            saveButton.setEnabled(false);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    if (selectedStudentId == null) {
                        studentDAO.save(student);
                    } else {
                        student.setId(selectedStudentId);
                        studentDAO.update(student);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    saveButton.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(StudentPanel.this,
                                selectedStudentId == null ? "Student successfully enrolled!" : "Student details successfully updated!",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshStudentTable();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        JOptionPane.showMessageDialog(StudentPanel.this,
                                cause.getMessage(), "Error Saving Student", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();

        } catch (ValidationException ve) {
            JOptionPane.showMessageDialog(this, ve.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
        if (isReadOnly || selectedStudentId == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student: " + nameField.getText() + " (" + rollNoField.getText() + ")?\n" +
                        "This will also remove all associated marks and fee records.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            deleteButton.setEnabled(false);
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    studentDAO.delete(selectedStudentId);
                    return null;
                }

                @Override
                protected void done() {
                    deleteButton.setEnabled(true);
                    try {
                        get();
                        JOptionPane.showMessageDialog(StudentPanel.this,
                                "Student deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshStudentTable();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        JOptionPane.showMessageDialog(StudentPanel.this,
                                cause.getMessage(), "Error Deleting Student", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
}
