package ui;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;

import dao.EmployeeDAO;
import dao.AttendanceDAO;
import model.AttendanceReport;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class AttendanceReportFrame extends JFrame {

    //==============================
    // DAO
    //==============================

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    //==============================
    // Color Palette & Fonts (Dashboard Theme)
    //==============================

    private static final Color COLOR_BG = new Color(241, 245, 249);           // Soft slate background
    private static final Color COLOR_CARD_BG = new Color(255, 255, 255);       // Pure White Cards
    private static final Color COLOR_PRIMARY = new Color(30, 41, 59);          // Slate Dark Navy
    private static final Color COLOR_ACCENT_BLUE = new Color(59, 130, 246);    // Indigo Blue
    private static final Color COLOR_ACCENT_GREEN = new Color(16, 185, 129);   // Emerald Green
    private static final Color COLOR_ACCENT_RED = new Color(239, 68, 68);      // Rose Red
    private static final Color COLOR_ACCENT_AMBER = new Color(245, 158, 11);   // Amber Yellow
    private static final Color COLOR_TEXT_DARK = new Color(15, 23, 42);        // Charcoal
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);    // Slate Gray

    private static final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 24);
    private static final Font FONT_LABEL = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_CELL = new Font("Segoe UI", Font.PLAIN, 13);

    //==============================
    // Attendance Report Data
    //==============================

    private java.util.ArrayList<AttendanceReport> attendanceReportList =
            new java.util.ArrayList<>();

    //==============================
    // Components
    //==============================

    private JTable table;
    private DefaultTableModel model;

    private JComboBox<String> cmbEmployee;
    private JComboBox<String> cmbStatus;

    private JTextField txtFromDate;
    private JTextField txtToDate;

    private JButton btnSearch;
    private JButton btnReset;
    private JButton btnPDF;
    private JButton btnBack;

    //==============================
    // Constructor
    //==============================

    public AttendanceReportFrame() {

        setTitle("Attendance Report");

        setSize(1200, 750);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initializeComponents();

        loadEmployees();

        btnSearch.addActionListener(
                e -> searchAttendanceReport()
        );

        btnReset.addActionListener(
                e -> resetFilters()
        );

        btnBack.addActionListener(
                e -> dispose()
        );

        btnPDF.addActionListener(
                e -> generateAttendancePDF()
        );

        cmbStatus.addItem("All");

        cmbStatus.addItem("Present");

        cmbStatus.addItem("Absent");

        cmbStatus.addItem("Leave");

        cmbStatus.addItem("Half Day");

        loadAttendanceReport();

        setVisible(true);
    }

    //==============================
    // UI Initialization
    //==============================

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        //------------------------------------
        // Header & Filter Panel (North)
        //------------------------------------

        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setOpaque(false);

        JLabel title = new JLabel("Attendance Report");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);
        topContainer.add(title, BorderLayout.NORTH);

        // Modern Card for Filters
        ModernCardPanel filterCardPanel = new ModernCardPanel(new GridBagLayout());
        filterCardPanel.setBackground(COLOR_CARD_BG);
        filterCardPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFromDate = createStyledTextField("yyyy-MM-dd");
        txtToDate = createStyledTextField("yyyy-MM-dd");
        cmbEmployee = createStyledComboBox();
        cmbStatus = createStyledComboBox();
        btnSearch = createStyledButton("Search", COLOR_ACCENT_BLUE, Color.WHITE);

        // Row 0: Labels
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0.2;
        filterCardPanel.add(createStyledLabel("From Date (yyyy-MM-dd)"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.2;
        filterCardPanel.add(createStyledLabel("To Date (yyyy-MM-dd)"), gbc);

        gbc.gridx = 2; gbc.weightx = 0.35;
        filterCardPanel.add(createStyledLabel("Employee"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.15;
        filterCardPanel.add(createStyledLabel("Status"), gbc);

        gbc.gridx = 4; gbc.weightx = 0.1;
        filterCardPanel.add(new JLabel(""), gbc);

        // Row 1: Inputs & Search Action
        gbc.gridy = 1;

        gbc.gridx = 0;
        filterCardPanel.add(txtFromDate, gbc);

        gbc.gridx = 1;
        filterCardPanel.add(txtToDate, gbc);

        gbc.gridx = 2;
        filterCardPanel.add(cmbEmployee, gbc);

        gbc.gridx = 3;
        filterCardPanel.add(cmbStatus, gbc);

        gbc.gridx = 4;
        filterCardPanel.add(btnSearch, gbc);

        topContainer.add(filterCardPanel, BorderLayout.CENTER);
        mainPanel.add(topContainer, BorderLayout.NORTH);

        //------------------------------------
        // Table Panel Area (Center)
        //------------------------------------

        ModernCardPanel tableCardPanel = new ModernCardPanel(new BorderLayout(0, 10));
        tableCardPanel.setBackground(COLOR_CARD_BG);
        tableCardPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        model = new DefaultTableModel(
                new Object[]{
                        "Employee ID",
                        "Employee Name",
                        "Date",
                        "Status",
                        "Reason"
                }, 0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

        };

        table = new JTable(model);
        table.setFont(FONT_TABLE_CELL);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(COLOR_TEXT_DARK);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(FONT_TABLE_HEADER);
        tableHeader.setOpaque(false);
        tableHeader.setBackground(COLOR_CARD_BG);
        tableHeader.setForeground(COLOR_TEXT_MUTED);
        ((DefaultTableCellRenderer) tableHeader.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));

        // Employee ID
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        // Date
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        // Status
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        tableCardPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(tableCardPanel, BorderLayout.CENTER);

        //------------------------------------
        // Bottom Buttons Bar (South)
        //------------------------------------

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottomPanel.setOpaque(false);

        btnPDF = createStyledButton("Generate PDF", COLOR_ACCENT_GREEN, Color.WHITE);
        btnReset = createStyledButton("Reset", COLOR_PRIMARY, Color.WHITE);
        btnBack = createStyledButton("Back", new Color(226, 232, 240), COLOR_TEXT_DARK);

        bottomPanel.add(btnPDF);
        bottomPanel.add(btnReset);
        bottomPanel.add(btnBack);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

    }

    //==========================================
    // Modern Custom Dialog Helper
    //==========================================

    private void showModernDialog(Component parent, String message, String title, int messageType) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernCardPanel contentPanel = new ModernCardPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        String iconText = "ℹ";
        Color accentColor = COLOR_ACCENT_BLUE;

        if (messageType == JOptionPane.ERROR_MESSAGE) {
            iconText = "⚠";
            accentColor = COLOR_ACCENT_RED;
        } else if (messageType == JOptionPane.WARNING_MESSAGE) {
            iconText = "⚡";
            accentColor = COLOR_ACCENT_AMBER;
        } else if (messageType == JOptionPane.INFORMATION_MESSAGE) {
            iconText = "✔";
            accentColor = COLOR_ACCENT_GREEN;
        }

        JLabel lblIcon = new JLabel(iconText, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(accentColor);
        lblIcon.setPreferredSize(new Dimension(36, 36));

        JLabel lblMessage = new JLabel("<html><body style='width: 280px;'>" + message.replace("\n", "<br>") + "</body></html>");
        lblMessage.setFont(FONT_TABLE_CELL);
        lblMessage.setForeground(COLOR_TEXT_DARK);

        JPanel bodyPanel = new JPanel(new BorderLayout(12, 0));
        bodyPanel.setOpaque(false);
        bodyPanel.add(lblIcon, BorderLayout.WEST);
        bodyPanel.add(lblMessage, BorderLayout.CENTER);

        JButton btnOk = createStyledButton("OK", COLOR_PRIMARY, Color.WHITE);
        btnOk.setPreferredSize(new Dimension(80, 32));
        btnOk.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnOk);

        contentPanel.add(bodyPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    //==========================================
    // UI Factory Helper Methods
    //==========================================

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(COLOR_TEXT_MUTED);
        return label;
    }

    private JTextField createStyledTextField(String defaultText) {
        JTextField textField = new JTextField(defaultText);
        textField.setFont(FONT_INPUT);
        textField.setPreferredSize(new Dimension(0, 34));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        return textField;
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> comboBox = new JComboBox<>();
        comboBox.setFont(FONT_INPUT);
        comboBox.setPreferredSize(new Dimension(0, 34));
        comboBox.setBackground(Color.WHITE);
        return comboBox;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 36));
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return button;
    }

    static class ModernCardPanel extends JPanel {
        public ModernCardPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        }
    }

    //==============================
    // DAO Operations & Business Logic
    //==============================

    private void loadEmployees() {

        cmbEmployee.removeAllItems();

        cmbEmployee.addItem("All Employees");

        for (var employee : employeeDAO.getAllEmployeeList()) {
            cmbEmployee.addItem(

                    employee.getEmployeeId()
                            + " - "
                            + employee.getEmployeeName()
                            + " ("
                            + employee.getEmploymentStatus()
                            + ")"

            );

        }

    }

    private void loadAttendanceReport() {

        model.setRowCount(0);

        attendanceReportList = attendanceDAO.getAttendanceReport();

        for (AttendanceReport report : attendanceReportList) {

            model.addRow(new Object[]{

                    report.getEmployeeId(),
                    report.getEmployeeName(),
                    report.getAttendanceDate(),
                    report.getStatus(),
                    report.getLeaveReason()

            });

        }

    }

    private void searchAttendanceReport() {

        model.setRowCount(0);

        String fromDate = txtFromDate.getText().trim();

        String toDate = txtToDate.getText().trim();

        if (!fromDate.isEmpty() &&
                !fromDate.equals("yyyy-MM-dd")) {

            try {

                java.sql.Date.valueOf(fromDate);

            } catch (Exception e) {

                showModernDialog(
                        this,
                        "Invalid From Date.\nUse yyyy-MM-dd",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;

            }

        }

        if (!toDate.isEmpty() &&
                !toDate.equals("yyyy-MM-dd")) {

            try {

                java.sql.Date.valueOf(toDate);

            } catch (Exception e) {

                showModernDialog(
                        this,
                        "Invalid To Date.\nUse yyyy-MM-dd",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;

            }

        }

        if ((!fromDate.isEmpty() && toDate.isEmpty())
                || (fromDate.isEmpty() && !toDate.isEmpty())) {

            showModernDialog(
                    this,
                    "Please enter both From Date and To Date.",
                    "Date Range Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;

        }

        String status =
                cmbStatus.getSelectedItem().toString();

        Integer employeeId = null;

        if (cmbEmployee.getSelectedIndex() != 0) {

            String employee =
                    cmbEmployee.getSelectedItem().toString();

            employeeId = Integer.parseInt(
                    employee.split(" - ")[0]
            );

        }

        if (fromDate.equals("yyyy-MM-dd")) {

            fromDate = "";

        }

        if (toDate.equals("yyyy-MM-dd")) {

            toDate = "";

        }

        attendanceReportList =
                attendanceDAO.filterAttendanceReport(
                        fromDate,
                        toDate,
                        employeeId,
                        status
                );

        for (AttendanceReport report : attendanceReportList) {

            model.addRow(new Object[]{

                    report.getEmployeeId(),

                    report.getEmployeeName(),

                    report.getAttendanceDate(),

                    report.getStatus(),

                    report.getLeaveReason()

            });

        }

    }

    private void resetFilters() {

        txtFromDate.setText("");

        txtToDate.setText("");

        cmbEmployee.setSelectedIndex(0);

        cmbStatus.setSelectedIndex(0);

        loadAttendanceReport();

    }

    private void generateAttendancePDF() {

        if (table.getRowCount() == 0) {

            showModernDialog(
                    this,
                    "No attendance records available.",
                    "Export Warning",
                    JOptionPane.WARNING_MESSAGE
            );

            return;

        }

        try {

            Document document = new Document();

            File folder = new File("Reports/Attendance");

            if (!folder.exists()) {

                folder.mkdirs();

            }

            String fileName =
                    "Attendance_Report_"
                            + new java.text.SimpleDateFormat(
                            "yyyy-MM-dd_HH-mm-ss"
                    ).format(new java.util.Date())
                            + ".pdf";

            File pdfFile = new File(folder, fileName);

            PdfWriter.getInstance(
                    document,
                    new FileOutputStream(pdfFile)
            );

            document.open();

            createAttendancePDF(document);

            document.close();

            showModernDialog(
                    this,
                    "Attendance Report generated successfully!\n\n"
                            + pdfFile.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            e.printStackTrace();

            showModernDialog(
                    this,
                    "Failed to generate Attendance Report.",
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    private void createAttendancePDF(Document document) throws Exception {

        com.itextpdf.text.Font titleFont =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA,
                        18,
                        com.itextpdf.text.Font.BOLD
                );

        Paragraph title =
                new Paragraph(
                        "DIGITAL EMPLOYEE MANAGEMENT SYSTEM",
                        titleFont
                );

        title.setAlignment(Element.ALIGN_CENTER);

        document.add(title);

        document.add(new Paragraph(" "));

        com.itextpdf.text.Font headingFont =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA,
                        14,
                        com.itextpdf.text.Font.BOLD
                );

        Paragraph heading =
                new Paragraph(
                        "ATTENDANCE REPORT",
                        headingFont
                );

        heading.setAlignment(Element.ALIGN_CENTER);

        document.add(heading);

        document.add(new Paragraph(" "));

        document.add(
                new Paragraph(
                        "Generated On : "
                                + new java.util.Date()
                )
        );

        document.add(new Paragraph(" "));

        document.add(new Paragraph(
                "From Date : "
                        + (txtFromDate.getText().isEmpty()
                        ? "All"
                        : txtFromDate.getText())
        ));

        document.add(new Paragraph(
                "To Date : "
                        + (txtToDate.getText().isEmpty()
                        ? "All"
                        : txtToDate.getText())
        ));

        document.add(new Paragraph(
                "Employee : "
                        + cmbEmployee.getSelectedItem()
        ));

        document.add(new Paragraph(
                "Status : "
                        + cmbStatus.getSelectedItem()
        ));

        document.add(new Paragraph(" "));

        PdfPTable pdfTable = new PdfPTable(5);

        pdfTable.setWidthPercentage(100);

        pdfTable.setSpacingBefore(10);

        pdfTable.setSpacingAfter(10);

        pdfTable.setWidths(new float[]{
                1.5f,
                3.5f,
                2.5f,
                2.0f,
                3.5f
        });

        pdfTable.addCell("Employee ID");

        pdfTable.addCell("Employee Name");

        pdfTable.addCell("Date");

        pdfTable.addCell("Status");

        pdfTable.addCell("Reason");

        for (AttendanceReport report : attendanceReportList) {

            pdfTable.addCell(String.valueOf(report.getEmployeeId()));

            pdfTable.addCell(report.getEmployeeName());

            pdfTable.addCell(String.valueOf(report.getAttendanceDate()));

            pdfTable.addCell(report.getStatus());

            pdfTable.addCell(
                    report.getLeaveReason() == null
                            ? ""
                            : report.getLeaveReason()
            );

        }

        document.add(pdfTable);

        document.add(new Paragraph(" "));

        document.add(
                new Paragraph(
                        "Total Records : " + attendanceReportList.size()
                )
        );

    }
}