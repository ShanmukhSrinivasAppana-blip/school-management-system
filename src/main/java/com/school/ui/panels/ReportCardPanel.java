package com.school.ui.panels;

import com.school.dao.ExamDAO;
import com.school.dao.ExamDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.model.Exam;
import com.school.model.ReportCard;
import com.school.model.Role;
import com.school.model.Student;
import com.school.service.ReportCardService;
import com.school.ui.components.CardPanel;
import com.school.ui.components.ModernButton;
import com.school.ui.components.ModernTable;
import com.school.ui.components.StatusCellRenderer;
import com.school.ui.components.UIConstants;
import com.school.util.ReportCardPrinter;
import com.school.util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.logging.Logger;

/**
 * Report Card panel for calculating student transcripts, ranking,
 * subject breakdowns, and printable PDF/dialog preview.
 */
public class ReportCardPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(ReportCardPanel.class.getName());

    private final ReportCardService reportCardService;
    private final StudentDAO studentDAO;
    private final ExamDAO examDAO;

    private JComboBox<String> classCombo;
    private JComboBox<ExamItem> examCombo;
    private JComboBox<StudentItem> studentCombo;

    private JLabel totalMarksVal;
    private JLabel percentageVal;
    private JLabel gradeVal;
    private JLabel rankVal;

    private ModernTable table;
    private DefaultTableModel tableModel;
    private ModernButton printBtn;

    private ReportCard currentReportCard = null;

    public static class ExamItem {
        final Long id;
        final String name;

        public ExamItem(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class StudentItem {
        final Long id;
        final String name;
        final String rollNo;

        public StudentItem(Long id, String name, String rollNo) {
            this.id = id;
            this.name = name;
            this.rollNo = rollNo;
        }

        @Override
        public String toString() {
            return rollNo + " - " + name;
        }
    }

    public ReportCardPanel() {
        this.reportCardService = new ReportCardService();
        this.studentDAO = new StudentDAOImpl();
        this.examDAO = new ExamDAOImpl();

        initComponents();
        loadClassOptions();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIConstants.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Top Filter Selection Card
        JPanel topCard = createSelectionCard();
        add(topCard, BorderLayout.NORTH);

        // 2. Center Content: KPI Summary + Subject Table
        JPanel centerContainer = new JPanel(new BorderLayout(0, 16));
        centerContainer.setOpaque(false);

        JPanel kpiRow = createKpiSummaryRow();
        centerContainer.add(kpiRow, BorderLayout.NORTH);

        JPanel tableCard = createTableCard();
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private JPanel createSelectionCard() {
        CardPanel card = new CardPanel(new BorderLayout(12, 10));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Official Student Report Cards");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.COLOR_TEXT_PRIMARY);

        printBtn = new ModernButton("🖨️  Print / Preview Report Card", ModernButton.Variant.SUCCESS);
        printBtn.setEnabled(false);
        printBtn.addActionListener(e -> {
            if (currentReportCard != null) {
                ReportCardPrinter.showReportCardPreview(this, currentReportCard);
            }
        });

        header.add(title, BorderLayout.WEST);
        header.add(printBtn, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Selectors
        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        selectors.setOpaque(false);

        // Class
        JPanel pClass = new JPanel(new BorderLayout(0, 4));
        pClass.setOpaque(false);
        JLabel lClass = new JLabel("Class");
        lClass.setFont(UIConstants.FONT_SMALL);
        lClass.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        classCombo = new JComboBox<>();
        classCombo.setPreferredSize(new Dimension(140, 36));
        classCombo.addActionListener(e -> onClassChanged());
        pClass.add(lClass, BorderLayout.NORTH);
        pClass.add(classCombo, BorderLayout.CENTER);

        // Exam
        JPanel pExam = new JPanel(new BorderLayout(0, 4));
        pExam.setOpaque(false);
        JLabel lExam = new JLabel("Examination");
        lExam.setFont(UIConstants.FONT_SMALL);
        lExam.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        examCombo = new JComboBox<>();
        examCombo.setPreferredSize(new Dimension(230, 36));
        pExam.add(lExam, BorderLayout.NORTH);
        pExam.add(examCombo, BorderLayout.CENTER);

        // Student
        JPanel pStudent = new JPanel(new BorderLayout(0, 4));
        pStudent.setOpaque(false);
        JLabel lStudent = new JLabel("Student");
        lStudent.setFont(UIConstants.FONT_SMALL);
        lStudent.setForeground(UIConstants.COLOR_TEXT_SECONDARY);
        studentCombo = new JComboBox<>();
        studentCombo.setPreferredSize(new Dimension(220, 36));
        pStudent.add(lStudent, BorderLayout.NORTH);
        pStudent.add(studentCombo, BorderLayout.CENTER);

        ModernButton genBtn = new ModernButton("Generate Card", ModernButton.Variant.PRIMARY);
        genBtn.setPreferredSize(new Dimension(130, 36));
        genBtn.addActionListener(e -> generateReportCard());

        JPanel pBtn = new JPanel(new BorderLayout(0, 4));
        pBtn.setOpaque(false);
        pBtn.add(new JLabel(" "), BorderLayout.NORTH);
        pBtn.add(genBtn, BorderLayout.CENTER);

        selectors.add(pClass);
        selectors.add(pExam);
        selectors.add(pStudent);
        selectors.add(pBtn);

        card.add(selectors, BorderLayout.CENTER);
        return card;
    }

    private JPanel createKpiSummaryRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 95));

        totalMarksVal = new JLabel("-- / --");
        percentageVal = new JLabel("--%");
        gradeVal = new JLabel("--");
        rankVal = new JLabel("--");

        row.add(createMiniCard("TOTAL MARKS", totalMarksVal, UIConstants.COLOR_PRIMARY, UIConstants.COLOR_INFO_BG));
        row.add(createMiniCard("PERCENTAGE", percentageVal, UIConstants.COLOR_ACCENT, new Color(204, 251, 241)));
        row.add(createMiniCard("FINAL GRADE", gradeVal, UIConstants.COLOR_SUCCESS, UIConstants.COLOR_SUCCESS_BG));
        row.add(createMiniCard("CLASS RANK", rankVal, UIConstants.COLOR_WARNING, UIConstants.COLOR_WARNING_BG));

        return row;
    }

    private CardPanel createMiniCard(String label, JLabel valueLabel, Color accent, Color bg) {
        CardPanel card = new CardPanel(new BorderLayout(10, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SMALL);
        lbl.setForeground(UIConstants.COLOR_TEXT_SECONDARY);

        valueLabel.setFont(UIConstants.FONT_TITLE);
        valueLabel.setForeground(accent);

        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(valueLabel);

        card.add(p, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTableCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 10));
        card.setBorderColor(UIConstants.COLOR_BORDER);

        JLabel tTitle = new JLabel("Subject-Wise Performance Breakdown");
        tTitle.setFont(UIConstants.FONT_HEADER);
        card.add(tTitle, BorderLayout.NORTH);

        String[] cols = {"SL", "Subject Name", "Max Marks", "Marks Obtained", "Percentage", "Grade", "Evaluation"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new ModernTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(220);

        JScrollPane scroll = ModernTable.createModernScrollPane(table);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private void loadClassOptions() {
        SwingWorker<List<String>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() {
                return studentDAO.getAllClasses();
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

        SwingWorker<ClassOptions, Void> worker = new SwingWorker<>() {
            @Override
            protected ClassOptions doInBackground() {
                List<Exam> exams = examDAO.findByClassName(selectedClass);
                List<Student> students = studentDAO.findByClass(selectedClass);
                return new ClassOptions(exams, students);
            }

            @Override
            protected void done() {
                try {
                    ClassOptions options = get();
                    examCombo.removeAllItems();
                    for (Exam e : options.exams) {
                        examCombo.addItem(new ExamItem(e.getId(), e.getName()));
                    }

                    studentCombo.removeAllItems();
                    SessionManager session = SessionManager.getInstance();

                    for (Student s : options.students) {
                        // If logged in as student, only show own profile
                        if (session.isStudent() && session.getCurrentStudent() != null) {
                            if (s.getId().equals(session.getCurrentStudent().getId())) {
                                studentCombo.addItem(new StudentItem(s.getId(), s.getName(), s.getRollNo()));
                            }
                        } else {
                            studentCombo.addItem(new StudentItem(s.getId(), s.getName(), s.getRollNo()));
                        }
                    }

                    if (session.isStudent()) {
                        studentCombo.setEnabled(false);
                        classCombo.setEnabled(false);
                    }
                } catch (Exception e) {
                    LOGGER.severe("Error loading class options: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void generateReportCard() {
        ExamItem selectedExam = (ExamItem) examCombo.getSelectedItem();
        StudentItem selectedStudent = (StudentItem) studentCombo.getSelectedItem();

        if (selectedExam == null || selectedStudent == null) {
            JOptionPane.showMessageDialog(this, "Please select an Exam and Student.", "Incomplete Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        printBtn.setEnabled(false);

        SwingWorker<ReportCard, Void> worker = new SwingWorker<>() {
            @Override
            protected ReportCard doInBackground() {
                return reportCardService.generateReportCard(selectedStudent.id, selectedExam.id);
            }

            @Override
            protected void done() {
                try {
                    currentReportCard = get();
                    displayReportCard(currentReportCard);
                    printBtn.setEnabled(true);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(ReportCardPanel.this,
                            cause.getMessage(), "Report Card Not Available", JOptionPane.INFORMATION_MESSAGE);
                    clearDisplay();
                }
            }
        };
        worker.execute();
    }

    private void displayReportCard(ReportCard card) {
        totalMarksVal.setText(card.getTotalMarksObtained().toPlainString() + " / " + card.getTotalMaxMarks().toPlainString());
        percentageVal.setText(String.format("%.1f%%", card.getOverallPercentage()));
        gradeVal.setText(card.getOverallGrade() + " (" + card.getOverallResult() + ")");
        rankVal.setText("Rank " + card.getClassRank() + " of " + card.getTotalStudentsInClass());

        tableModel.setRowCount(0);
        int sl = 1;
        for (ReportCard.SubjectScore score : card.getSubjectScores()) {
            tableModel.addRow(new Object[]{
                    sl++,
                    score.getSubjectName(),
                    score.getMaxMarks().toPlainString(),
                    score.getMarksObtained().toPlainString(),
                    String.format("%.1f%%", score.getPercentage()),
                    score.getGrade(),
                    score.getRemarks()
            });
        }
    }

    private void clearDisplay() {
        currentReportCard = null;
        totalMarksVal.setText("-- / --");
        percentageVal.setText("--%");
        gradeVal.setText("--");
        rankVal.setText("--");
        tableModel.setRowCount(0);
        printBtn.setEnabled(false);
    }

    private static class ClassOptions {
        final List<Exam> exams;
        final List<Student> students;

        ClassOptions(List<Exam> exams, List<Student> students) {
            this.exams = exams;
            this.students = students;
        }
    }
}
