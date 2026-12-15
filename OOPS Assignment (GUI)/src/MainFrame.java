import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Main window of the application (extends JFrame - Inheritance).
 * Contains the input form, filter/search bar, JTable and summary label.
 */
public class MainFrame extends JFrame {

    private static final String[] SUBJECTS = {
        "English", "General Knowledge", "Elementary Mathematics", "General Ability Test",
        "Reasoning", "Current Affairs", "Polity", "History", "Geography",
        "Economics", "Science", "Full Paper"
    };

    private final TestRecordDAO dao = new TestRecordDAO();

    // form components
    private JComboBox<String> cmbExam;
    private JComboBox<String> cmbSubject;
    private JTextField txtDate, txtMarks, txtMaxMarks, txtAccuracy;
    private JTextArea txtWeak, txtMistakes;

    // filter / search components
    private JComboBox<String> cmbFilterExam, cmbFilterSubject;
    private JTextField txtSearch;

    // table and summary
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblSummary;

    private int selectedId = -1;   // id of the record selected in the table

    public MainFrame() {
        super("Competitive Exam Preparation Analysis");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        lblSummary = new JLabel(" ");
        lblSummary.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));
        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.BOLD, 13f));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(lblSummary, BorderLayout.SOUTH);

        loadExamNames();
        refreshSubjectFilter();
        loadTable();
    }

    // =====================================================
    //  UI BUILDING
    // =====================================================

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Test Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        cmbExam = new JComboBox<>();
        cmbSubject = new JComboBox<>(SUBJECTS);
        cmbSubject.setEditable(true);
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        txtMarks = new JTextField(8);
        txtMaxMarks = new JTextField(8);
        txtAccuracy = new JTextField(8);

        addField(form, g, 0, 0, "Exam:", cmbExam);
        addField(form, g, 0, 2, "Subject:", cmbSubject);
        addField(form, g, 0, 4, "Test Date (YYYY-MM-DD):", txtDate);
        addField(form, g, 1, 0, "Marks Obtained:", txtMarks);
        addField(form, g, 1, 2, "Maximum Marks:", txtMaxMarks);
        addField(form, g, 1, 4, "Accuracy (%):", txtAccuracy);

        // weak points and mistakes boxes
        txtWeak = new JTextArea(3, 30);
        txtMistakes = new JTextArea(3, 30);
        for (JTextArea a : new JTextArea[]{txtWeak, txtMistakes}) {
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
        }
        JScrollPane spWeak = new JScrollPane(txtWeak);
        spWeak.setBorder(BorderFactory.createTitledBorder("Weak Points"));
        JScrollPane spMist = new JScrollPane(txtMistakes);
        spMist.setBorder(BorderFactory.createTitledBorder("Mistakes Not To Repeat"));

        JPanel boxes = new JPanel(new GridLayout(1, 2, 10, 0));
        boxes.add(spWeak);
        boxes.add(spMist);

        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 6;
        g.weightx = 1;
        form.add(boxes, g);
        g.gridwidth = 1;

        // buttons
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> addRecord());
        btnUpdate.addActionListener(e -> updateRecord());
        btnDelete.addActionListener(e -> deleteRecord());
        btnClear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        return top;
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, int col, String label, JComponent comp) {
        g.gridy = row;
        g.gridx = col;
        g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = col + 1;
        g.weightx = 1;
        panel.add(comp, g);
    }

    private JPanel buildTablePanel() {
        // filter and search bar
        cmbFilterExam = new JComboBox<>();
        cmbFilterSubject = new JComboBox<>();
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search / Apply Filter");
        JButton btnReset = new JButton("Reset");
        JButton btnSummary = new JButton("Show Summary");

        btnSearch.addActionListener(e -> loadTable());
        btnReset.addActionListener(e -> resetFilters());
        btnSummary.addActionListener(e -> showSummary());
        txtSearch.addActionListener(e -> loadTable());   // Enter key also searches

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filters.setBorder(BorderFactory.createTitledBorder("Filter and Search"));
        filters.add(new JLabel("Exam:"));
        filters.add(cmbFilterExam);
        filters.add(new JLabel("Subject:"));
        filters.add(cmbFilterSubject);
        filters.add(new JLabel("Keyword:"));
        filters.add(txtSearch);
        filters.add(btnSearch);
        filters.add(btnReset);
        filters.add(btnSummary);

        // table
        String[] cols = {"ID", "Exam", "Subject", "Date", "Marks", "Max Marks",
                         "Accuracy %", "Weak Points", "Mistakes"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(7).setPreferredWidth(220);
        table.getColumnModel().getColumn(8).setPreferredWidth(220);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================
    //  LOADING DATA
    // =====================================================

    private void loadExamNames() {
        try {
            cmbExam.removeAllItems();
            cmbFilterExam.removeAllItems();
            cmbFilterExam.addItem("All");
            for (String name : dao.getExamNames()) {
                cmbExam.addItem(name);
                cmbFilterExam.addItem(name);
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void refreshSubjectFilter() {
        try {
            Object old = cmbFilterSubject.getSelectedItem();
            cmbFilterSubject.removeAllItems();
            cmbFilterSubject.addItem("All");
            for (String s : dao.getSubjects()) {
                cmbFilterSubject.addItem(s);
            }
            if (old != null) {
                cmbFilterSubject.setSelectedItem(old);
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadTable() {
        try {
            String exam = (String) cmbFilterExam.getSelectedItem();
            String subject = (String) cmbFilterSubject.getSelectedItem();
            List<TestRecord> list = dao.search(exam, subject, txtSearch.getText());

            model.setRowCount(0);
            double totalMarks = 0, totalAcc = 0;
            for (TestRecord r : list) {
                model.addRow(new Object[]{
                    r.getId(), r.getExamName(), r.getSubject(), r.getTestDate(),
                    r.getMarks(), r.getMaxMarks(), r.getAccuracy(),
                    r.getWeakPoints(), r.getMistakes()});
                totalMarks += r.getMarks();
                totalAcc += r.getAccuracy();
            }

            if (list.isEmpty()) {
                lblSummary.setText("No records found.");
            } else {
                int n = list.size();
                lblSummary.setText(String.format(
                    "Records shown: %d   |   Average Marks: %.2f   |   Average Accuracy: %.2f %%",
                    n, totalMarks / n, totalAcc / n));
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void resetFilters() {
        cmbFilterExam.setSelectedIndex(0);
        txtSearch.setText("");
        refreshSubjectFilter();
        cmbFilterSubject.setSelectedIndex(0);
        loadTable();
    }

    // =====================================================
    //  BUTTON ACTIONS (CRUD)
    // =====================================================

    private void addRecord() {
        TestRecord r = readForm();
        if (r == null) {
            return;
        }
        try {
            dao.insert(r);
            JOptionPane.showMessageDialog(this, "Record added successfully.");
            clearForm();
            refreshSubjectFilter();
            loadTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updateRecord() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a record from the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TestRecord r = readForm();
        if (r == null) {
            return;
        }
        r.setId(selectedId);
        try {
            dao.update(r);
            JOptionPane.showMessageDialog(this, "Record updated successfully.");
            clearForm();
            refreshSubjectFilter();
            loadTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteRecord() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a record from the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            clearForm();
            refreshSubjectFilter();
            loadTable();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showSummary() {
        try {
            List<Object[]> rows = dao.getSummary();
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No records yet.");
                return;
            }
            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Exam", "Subject", "Tests", "Avg Marks", "Avg Accuracy %"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (Object[] row : rows) {
                m.addRow(row);
            }
            JScrollPane sp = new JScrollPane(new JTable(m));
            sp.setPreferredSize(new Dimension(550, 250));
            JOptionPane.showMessageDialog(this, sp, "Summary: Average per Exam and Subject",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // =====================================================
    //  FORM HELPERS
    // =====================================================

    /** Copies the clicked table row into the input form. */
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        cmbExam.setSelectedItem(model.getValueAt(row, 1));
        cmbSubject.setSelectedItem(model.getValueAt(row, 2));
        txtDate.setText(String.valueOf(model.getValueAt(row, 3)));
        txtMarks.setText(String.valueOf(model.getValueAt(row, 4)));
        txtMaxMarks.setText(String.valueOf(model.getValueAt(row, 5)));
        txtAccuracy.setText(String.valueOf(model.getValueAt(row, 6)));
        txtWeak.setText(valueOrEmpty(model.getValueAt(row, 7)));
        txtMistakes.setText(valueOrEmpty(model.getValueAt(row, 8)));
    }

    private String valueOrEmpty(Object o) {
        return o == null ? "" : o.toString();
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        cmbExam.setSelectedIndex(0);
        cmbSubject.setSelectedIndex(0);
        txtDate.setText(LocalDate.now().toString());
        txtMarks.setText("");
        txtMaxMarks.setText("");
        txtAccuracy.setText("");
        txtWeak.setText("");
        txtMistakes.setText("");
    }

    /** Reads and validates the form. Returns null if any input is invalid. */
    private TestRecord readForm() {
        try {
            String exam = (String) cmbExam.getSelectedItem();
            if (exam == null) {
                throw new IllegalArgumentException("Please select an exam.");
            }

            String subject = cmbSubject.getEditor().getItem().toString().trim();
            if (subject.isEmpty()) {
                throw new IllegalArgumentException("Subject cannot be empty.");
            }

            String date = txtDate.getText().trim();
            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Date must be in YYYY-MM-DD format (e.g. 2026-12-09).");
            }

            double marks = parseNumber(txtMarks.getText(), "Marks");
            double maxMarks = parseNumber(txtMaxMarks.getText(), "Maximum marks");
            double accuracy = parseNumber(txtAccuracy.getText(), "Accuracy");

            if (maxMarks <= 0) {
                throw new IllegalArgumentException("Maximum marks must be greater than 0.");
            }
            if (marks > maxMarks) {
                throw new IllegalArgumentException("Marks cannot be more than maximum marks.");
            }
            if (marks < -maxMarks) {
                throw new IllegalArgumentException("Marks are too low (below -maximum marks).");
            }
            if (accuracy < 0 || accuracy > 100) {
                throw new IllegalArgumentException("Accuracy must be between 0 and 100.");
            }

            return new TestRecord(0, exam, subject, date, marks, maxMarks, accuracy,
                    txtWeak.getText().trim(), txtMistakes.getText().trim());

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private double parseNumber(String text, String fieldName) {
        try {
            double v = Double.parseDouble(text.trim());
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
