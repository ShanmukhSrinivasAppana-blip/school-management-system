package com.school.ui.panels;

import com.school.dao.ExamDAO;
import com.school.dao.ExamDAOImpl;
import com.school.dao.MarkDAO;
import com.school.dao.MarkDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.dao.SubjectDAO;
import com.school.dao.SubjectDAOImpl;
import com.school.exception.ValidationException;
import com.school.model.Exam;
import com.school.model.Mark;
import com.school.model.Student;
import com.school.model.Subject;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.StatusCellRenderer;
import com.school.ui.components.UIConstants;
import com.school.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Examination Marks Entry & Gradebook panel.
 * Supports class-exam-subject selection, editable inline marks entry,
 * validation against max marks, and transactional batch saving.
 */
public class ExamMarksPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(ExamMarksPanel.class.getName());

    private final StudentDAO studentDAO;
    private final ExamDAO examDAO;
    private final SubjectDAO subjectDAO;
    private final MarkDAO markDAO;

    private JComboBox<String> classCombo;
    private JComboBox<ExamItem> examCombo;
    private JComboBox<SubjectItem> subjectCombo;
    private JLabel maxMarksBadge;

    private ModernTable table;
    private DefaultTableModel tableModel;
    private boolean isUpdatingModel = false;

    private JLabel averageLabel;
    private JLabel highestLabel;
    private JLabel passRateLabel;
    private ModernButton saveBatchButton;

    public static class ExamItem {
        final Long id;
        final String name;
        final int maxMarks;

        public ExamItem(Long id, String name, int maxMarks) {
            this.id = id;
            this.name = name;
            this.maxMarks = maxMarks;
        }

        @Override
        public String toString() {
            return name + " (" + maxMarks + " marks)";
        }
    }

    public static class SubjectItem {
        final Long id;
        final String name;

        public SubjectItem(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public ExamMarksPanel() {
        this.studentDAO = new StudentDAOImpl();
        this.examDAO = new ExamDAOImpl();
        this.subjectDAO = new SubjectDAOImpl();
        this.markDAO = new MarkDAOImpl();

        initComponents();
        loadClassOptions();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIConstants.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Filter Selection Card
        JPanel topCard = createSelectionCard();
        add(topCard, BorderLayout.NORTH);

        // 2. Center Editable Table
        JPanel centerPanel = createTablePanel();
        add(centerPanel, BorderLayout.CENTER);

        // 3. Bottom Action & Statistics Bar
        JPanel bottomBar = createBottomBar();
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JPanel createSelectionCard() {
        CardPanel card = new CardPanel(new BorderLayout(12, 10));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Examination Marks Entry");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        maxMarksBadge = new JLabel("Max Marks: 100");
        maxMarksBadge.setFont(UIConstants.FONT_REGULAR_BOLD);
        maxMarksBadge.setForeground(UIConstants.COLOR_PRIMARY);
        maxMarksBadge.setBackground(UIConstants.COLOR_INFO_BG);
        maxMarksBadge.setOpaque(true);
        maxMarksBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        header.add(title, BorderLayout.WEST);
        header.add(maxMarksBadge, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Dropdowns Row
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        selectors.setOpaque(false);

        // Class Selector
        JPanel pClass = new JPanel(new BorderLayout(0, 4));
        pClass.setOpaque(false);
        JLabel lblClass = new JLabel("Select Class");
        lblClass.setFont(UIConstants.FONT_SMALL);
        lblClass.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        classCombo = new JComboBox<>();
        classCombo.setFont(UIConstants.FONT_REGULAR);
        classCombo.setPreferredSize(new Dimension(150, 36));
        classCombo.addActionListener(e -> onClassChanged());
        pClass.add(lblClass, BorderLayout.NORTH);
        pClass.add(classCombo, BorderLayout.CENTER);

        // Exam Selector
        JPanel pExam = new JPanel(new BorderLayout(0, 4));
        pExam.setOpaque(false);
        JLabel lblExam = new JLabel("Select Examination");
        lblExam.setFont(UIConstants.FONT_SMALL);
        lblExam.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        examCombo = new JComboBox<>();
        examCombo.setFont(UIConstants.FONT_REGULAR);
        examCombo.setPreferredSize(new Dimension(230, 36));
        examCombo.addActionListener(e -> onExamChanged());
        pExam.add(lblExam, BorderLayout.NORTH);
        pExam.add(examCombo, BorderLayout.CENTER);

        // Subject Selector
        JPanel pSubj = new JPanel(new BorderLayout(0, 4));
        pSubj.setOpaque(false);
        JLabel lblSubj = new JLabel("Select Subject");
        lblSubj.setFont(UIConstants.FONT_SMALL);
        lblSubj.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        subjectCombo = new JComboBox<>();
        subjectCombo.setFont(UIConstants.FONT_REGULAR);
        subjectCombo.setPreferredSize(new Dimension(180, 36));
        pSubj.add(lblSubj, BorderLayout.NORTH);
        pSubj.add(subjectCombo, BorderLayout.CENTER);

        // Load Button
        ModernButton loadBtn = new ModernButton("Load Students", ModernButton.Variant.PRIMARY);
        loadBtn.setPreferredSize(new Dimension(130, 36));
        loadBtn.addActionListener(e -> loadMarksData());

        JPanel pBtn = new JPanel(new BorderLayout(0, 4));
        pBtn.setOpaque(false);
        pBtn.add(new JLabel(" "), BorderLayout.NORTH); // Spacer
        pBtn.add(loadBtn, BorderLayout.CENTER);

        selectors.add(pClass);
        selectors.add(pExam);
        selectors.add(pSubj);
        selectors.add(pBtn);

        card.add(selectors, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTablePanel() {
        CardPanel card = new CardPanel(new BorderLayout(0, 8));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel hint = new JLabel("💡 Tip: Double-click or select 'Marks Obtained' to enter/edit student scores directly.");
        hint.setFont(UIConstants.FONT_SMALL);
        hint.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 0));
        card.add(hint, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Roll No", "Student Name", "Marks Obtained (Edit)", "Max Marks", "Percentage (%)", "Result Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Only Marks Obtained column is editable
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return BigDecimal.class;
                return Object.class;
            }
        };

        table = new ModernTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(95);
        table.getColumnModel().getColumn(2).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Apply Status pill renderer to column 6
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        // Listen for marks cell edits
        tableModel.addTableModelListener(e -> {
            if (isUpdatingModel) return;
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 3) {
                int row = e.getFirstRow();
                onMarkCellEdited(row);
            }
        });

        JScrollPane scrollPane = ModernTable.createModernScrollPane(table);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBottomBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setOpaque(false);

        // Left summary stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        statsPanel.setOpaque(false);

        averageLabel = new JLabel("Class Avg: --");
        averageLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        averageLabel.setForeground(UIConstants.COLOR_PRIMARY);

        highestLabel = new JLabel("Top Score: --");
        highestLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        highestLabel.setForeground(UIConstants.COLOR_SUCCESS);

        passRateLabel = new JLabel("Pass Rate: --");
        passRateLabel.setFont(UIConstants.FONT_REGULAR_BOLD);
        passRateLabel.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        statsPanel.add(averageLabel);
        statsPanel.add(new JLabel("•"));
        statsPanel.add(highestLabel);
        statsPanel.add(new JLabel("•"));
        statsPanel.add(passRateLabel);

        bar.add(statsPanel, BorderLayout.WEST);

        // Right Save Action
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        ModernButton reloadBtn = new ModernButton("Reset", ModernButton.Variant.OUTLINE);
        reloadBtn.setPreferredSize(new Dimension(80, 38));
        reloadBtn.addActionListener(e -> loadMarksData());

        saveBatchButton = new ModernButton("💾  Save All Marks (Batch)", ModernButton.Variant.SUCCESS);
        saveBatchButton.setPreferredSize(new Dimension(200, 38));
        saveBatchButton.addActionListener(e -> handleBatchSave());

        actions.add(reloadBtn);
        actions.add(saveBatchButton);

        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private void loadClassOptions() {
        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                List<String> list = studentDAO.getAllClasses();
                if (list.isEmpty()) {
                    list = List.of("Class 10", "Class 9");
                }
                return list;
            }

            @Override
            protected void done() {
                try {
                    List<String> classes = get();
                    classCombo.removeAllItems();
                    for (String c : classes) {
                        classCombo.addItem(c);
                    }
                    if (classCombo.getItemCount() > 0) {
                        onClassChanged();
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading classes: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onClassChanged() {
        String selectedClass = (String) classCombo.getSelectedItem();
        if (selectedClass == null) return;

        SwingWorker<ClassPrerequisites, Void> worker = new SwingWorker<>() {
            @Override
            protected ClassPrerequisites doInBackground() {
                List<Exam> exams = examDAO.findByClassName(selectedClass);
                List<Subject> subjects = subjectDAO.findByClassName(selectedClass);
                return new ClassPrerequisites(exams, subjects);
            }

            @Override
            protected void done() {
                try {
                    ClassPrerequisites cp = get();
                    examCombo.removeAllItems();
                    for (Exam e : cp.exams) {
                        examCombo.addItem(new ExamItem(e.getId(), e.getName(), e.getMaxMarks()));
                    }

                    subjectCombo.removeAllItems();
                    for (Subject s : cp.subjects) {
                        subjectCombo.addItem(new SubjectItem(s.getId(), s.getName()));
                    }

                    onExamChanged();
                } catch (Exception e) {
                    LOGGER.severe("Error loading exams and subjects: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onExamChanged() {
        ExamItem item = (ExamItem) examCombo.getSelectedItem();
        if (item != null) {
            maxMarksBadge.setText("Max Marks: " + item.maxMarks);
        }
    }

    private void loadMarksData() {
        String selectedClass = (String) classCombo.getSelectedItem();
        ExamItem selectedExam = (ExamItem) examCombo.getSelectedItem();
        SubjectItem selectedSubject = (SubjectItem) subjectCombo.getSelectedItem();

        if (selectedClass == null || selectedExam == null || selectedSubject == null) {
            JOptionPane.showMessageDialog(this, "Please select class, exam, and subject.", "Selection Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        saveBatchButton.setEnabled(false);

        SwingWorker<MarksLoadResult, Void> worker = new SwingWorker<>() {
            @Override
            protected MarksLoadResult doInBackground() {
                List<Student> students = studentDAO.findByClass(selectedClass);
                List<Mark> existingMarks = markDAO.findByExamAndSubject(selectedExam.id, selectedSubject.id);

                Map<Long, Mark> markByStudent = new HashMap<>();
                for (Mark m : existingMarks) {
                    markByStudent.put(m.getStudentId(), m);
                }

                return new MarksLoadResult(students, markByStudent);
            }

            @Override
            protected void done() {
                saveBatchButton.setEnabled(true);
                try {
                    MarksLoadResult result = get();
                    populateMarksTable(result.students, result.marksMap, selectedExam.maxMarks);
                } catch (Exception e) {
                    LOGGER.severe("Error loading marks: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void populateMarksTable(List<Student> students, Map<Long, Mark> marksMap, int maxMarks) {
        isUpdatingModel = true;
        tableModel.setRowCount(0);

        for (Student s : students) {
            Mark m = marksMap.get(s.getId());
            BigDecimal markObtained = m != null ? m.getMarksObtained() : null;

            String pctStr = "--";
            String status = "PENDING";

            if (markObtained != null) {
                double pct = markObtained.doubleValue() / maxMarks * 100.0;
                pctStr = String.format("%.1f%%", pct);
                status = pct >= 40.0 ? "PASS" : "FAIL";
            }

            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getRollNo(),
                    s.getName(),
                    markObtained,
                    maxMarks,
                    pctStr,
                    status
            });
        }

        isUpdatingModel = false;
        recalculateStats(maxMarks);
    }

    private void onMarkCellEdited(int row) {
        ExamItem selectedExam = (ExamItem) examCombo.getSelectedItem();
        if (selectedExam == null) return;

        Object val = tableModel.getValueAt(row, 3);
        BigDecimal mark = null;

        if (val != null) {
            if (val instanceof BigDecimal) {
                mark = (BigDecimal) val;
            } else {
                try {
                    String str = val.toString().trim();
                    if (!str.isEmpty()) {
                        mark = new BigDecimal(str);
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid numeric mark.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    isUpdatingModel = true;
                    tableModel.setValueAt(null, row, 3);
                    tableModel.setValueAt("--", row, 5);
                    tableModel.setValueAt("PENDING", row, 6);
                    isUpdatingModel = false;
                    return;
                }
            }
        }

        if (mark != null) {
            if (mark.compareTo(BigDecimal.ZERO) < 0 || mark.compareTo(BigDecimal.valueOf(selectedExam.maxMarks)) > 0) {
                JOptionPane.showMessageDialog(this,
                        "Marks must be between 0 and " + selectedExam.maxMarks + ". Found: " + mark,
                        "Invalid Mark Range", JOptionPane.WARNING_MESSAGE);
                isUpdatingModel = true;
                tableModel.setValueAt(null, row, 3);
                tableModel.setValueAt("--", row, 5);
                tableModel.setValueAt("PENDING", row, 6);
                isUpdatingModel = false;
                return;
            }

            double pct = mark.doubleValue() / selectedExam.maxMarks * 100.0;
            String pctStr = String.format("%.1f%%", pct);
            String status = pct >= 40.0 ? "PASS" : "FAIL";

            isUpdatingModel = true;
            tableModel.setValueAt(mark, row, 3);
            tableModel.setValueAt(pctStr, row, 5);
            tableModel.setValueAt(status, row, 6);
            isUpdatingModel = false;
        } else {
            isUpdatingModel = true;
            tableModel.setValueAt("--", row, 5);
            tableModel.setValueAt("PENDING", row, 6);
            isUpdatingModel = false;
        }

        recalculateStats(selectedExam.maxMarks);
    }

    private void recalculateStats(int maxMarks) {
        int totalRows = tableModel.getRowCount();
        if (totalRows == 0) {
            averageLabel.setText("Class Avg: --");
            highestLabel.setText("Top Score: --");
            passRateLabel.setText("Pass Rate: --");
            return;
        }

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal highest = BigDecimal.ZERO;
        int gradedCount = 0;
        int passCount = 0;

        for (int i = 0; i < totalRows; i++) {
            Object val = tableModel.getValueAt(i, 3);
            if (val instanceof BigDecimal mark) {
                sum = sum.add(mark);
                if (mark.compareTo(highest) > 0) {
                    highest = mark;
                }
                gradedCount++;
                if (mark.doubleValue() / maxMarks * 100.0 >= 40.0) {
                    passCount++;
                }
            }
        }

        if (gradedCount > 0) {
            BigDecimal avg = sum.divide(BigDecimal.valueOf(gradedCount), 1, RoundingMode.HALF_UP);
            double passRate = (double) passCount / gradedCount * 100.0;
            averageLabel.setText(String.format("Class Avg: %.1f / %d", avg.doubleValue(), maxMarks));
            highestLabel.setText(String.format("Top Score: %.1f", highest.doubleValue()));
            passRateLabel.setText(String.format("Pass Rate: %.1f%% (%d/%d passed)", passRate, passCount, gradedCount));
        } else {
            averageLabel.setText("Class Avg: --");
            highestLabel.setText("Top Score: --");
            passRateLabel.setText("Pass Rate: --");
        }
    }

    private void handleBatchSave() {
        ExamItem selectedExam = (ExamItem) examCombo.getSelectedItem();
        SubjectItem selectedSubject = (SubjectItem) subjectCombo.getSelectedItem();

        if (selectedExam == null || selectedSubject == null) {
            JOptionPane.showMessageDialog(this, "Please select an Exam and Subject before saving.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Mark> marksToSave = new ArrayList<>();
        int rows = tableModel.getRowCount();

        for (int i = 0; i < rows; i++) {
            Long studentId = (Long) tableModel.getValueAt(i, 0);
            Object markVal = tableModel.getValueAt(i, 3);

            if (markVal != null) {
                BigDecimal markObtained;
                if (markVal instanceof BigDecimal) {
                    markObtained = (BigDecimal) markVal;
                } else {
                    markObtained = new BigDecimal(markVal.toString().trim());
                }
                marksToSave.add(new Mark(studentId, selectedExam.id, selectedSubject.id, markObtained));
            }
        }

        if (marksToSave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No marks entered to save.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        saveBatchButton.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                markDAO.saveOrUpdateBatch(marksToSave);
                return null;
            }

            @Override
            protected void done() {
                saveBatchButton.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(ExamMarksPanel.this,
                            "Successfully saved " + marksToSave.size() + " marks via secure transaction!",
                            "Marks Saved", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(ExamMarksPanel.this,
                            cause.getMessage(), "Error Saving Marks", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private static class ClassPrerequisites {
        final List<Exam> exams;
        final List<Subject> subjects;

        ClassPrerequisites(List<Exam> exams, List<Subject> subjects) {
            this.exams = exams;
            this.subjects = subjects;
        }
    }

    private static class MarksLoadResult {
        final List<Student> students;
        final Map<Long, Mark> marksMap;

        MarksLoadResult(List<Student> students, Map<Long, Mark> marksMap) {
            this.students = students;
            this.marksMap = marksMap;
        }
    }
}
