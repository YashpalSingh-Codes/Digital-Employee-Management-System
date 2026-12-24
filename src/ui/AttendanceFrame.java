package ui;

import java.util.ArrayList;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import dao.AttendanceDAO;
import dao.EmployeeDAO;
import model.Attendance;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class AttendanceFrame extends JFrame {

    //==========================================
    // DAO
    //==========================================

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    //==========================================
    // Color Palette & Fonts (Dashboard Theme)
    //==========================================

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
    private static final Font FONT_CARD_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    private static final Font FONT_CARD_VALUE = new Font("Segoe UI Bold", Font.PLAIN, 22);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_CELL = new Font("Segoe UI", Font.PLAIN, 13);

    //==========================================
    // Components
    //==========================================

    private JTable table;
    private DefaultTableModel model;

    private JButton btnSaveAttendance;
    private JButton btnBack;

    private JLabel lblDate;
    private JLabel lblTotalEmployee;
    private JLabel lblPresent;
    private JLabel lblLeave;
    private JLabel lblAbsent;
    private JLabel lblHalfDay;

    // Value sub-labels for clean card rendering
    private JLabel valTotalEmployee;
    private JLabel valPresent;
    private JLabel valLeave;
    private JLabel valAbsent;
    private JLabel valHalfDay;

    //==========================================
    // Constructor
    //==========================================

    public AttendanceFrame() {

        setTitle("Daily Attendance");

        setSize(1200, 750);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeComponents();

        loadEmployeeData();

        setupStatusColumn();

        registerTableListener();

        lblDate.setText("Date: " + java.time.LocalDate.now());

        setVisible(true);

    }

    //==========================================
    // Initialize Components
    //==========================================

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        //--------------------------------------
        // Header Panel (Title + Date)
        //--------------------------------------

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Daily Attendance");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);

        lblDate = new JLabel();
        lblDate.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        lblDate.setForeground(COLOR_TEXT_MUTED);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(lblDate, BorderLayout.EAST);

        //--------------------------------------
        // Information Cards Grid Panel (North)
        //--------------------------------------

        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setOpaque(false);
        topContainer.add(headerPanel, BorderLayout.NORTH);

        JPanel infoCardsGrid = new JPanel(new GridLayout(1, 5, 12, 0));
        infoCardsGrid.setOpaque(false);

        // Card 1: Total
        lblTotalEmployee = new JLabel("Total Employees: 0");
        valTotalEmployee = createStatCard("TOTAL", "0", COLOR_PRIMARY, infoCardsGrid);

        // Card 2: Present
        lblPresent = new JLabel("Present : 0");
        valPresent = createStatCard("PRESENT", "0", COLOR_ACCENT_GREEN, infoCardsGrid);

        // Card 3: Absent
        lblAbsent = new JLabel("Absent : 0");
        valAbsent = createStatCard("ABSENT", "0", COLOR_ACCENT_RED, infoCardsGrid);

        // Card 4: Half Day
        lblHalfDay = new JLabel("Half Day : 0");
        valHalfDay = createStatCard("HALF DAY", "0", COLOR_ACCENT_AMBER, infoCardsGrid);

        // Card 5: Leave
        lblLeave = new JLabel("Leave : 0");
        valLeave = createStatCard("LEAVE", "0", COLOR_ACCENT_BLUE, infoCardsGrid);

        topContainer.add(infoCardsGrid, BorderLayout.CENTER);
        mainPanel.add(topContainer, BorderLayout.NORTH);

        //--------------------------------------
        // Table Panel Area (Center)
        //--------------------------------------

        ModernCardPanel tableCardPanel = new ModernCardPanel(new BorderLayout(0, 10));
        tableCardPanel.setBackground(COLOR_CARD_BG);
        tableCardPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        model = new DefaultTableModel(
                new Object[]{
                        "Employee ID",
                        "Employee Name",
                        "Department",
                        "Status",
                        "Leave Left",
                        "Reason"
                }, 0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {

                // Status column is always editable
                if (column == 3) {
                    return true;
                }

                // Reason column editable only when status is Leave
                if (column == 5) {

                    Object status = getValueAt(row, 3);

                    return status != null &&
                            status.toString().equalsIgnoreCase("Leave");
                }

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

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(250);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(FONT_TABLE_HEADER);
        tableHeader.setOpaque(false);
        tableHeader.setBackground(COLOR_CARD_BG);
        tableHeader.setForeground(COLOR_TEXT_MUTED);
        tableHeader.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) tableHeader.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        centerRenderer.setBorder(
                new EmptyBorder(0, 8, 0, 8)
        );

        // Employee ID
        table.getColumnModel()
                .getColumn(0)
                .setCellRenderer(centerRenderer);

        // Leave Left
        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(centerRenderer);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        tableCardPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(tableCardPanel, BorderLayout.CENTER);

        //--------------------------------------
        // Bottom Buttons
        //--------------------------------------

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        bottomPanel.setOpaque(false);

        btnSaveAttendance = createStyledButton("Save Attendance", COLOR_ACCENT_BLUE, Color.WHITE);
        btnBack = createStyledButton("Back", new Color(226, 232, 240), COLOR_TEXT_DARK);

        bottomPanel.add(btnBack);
        bottomPanel.add(btnSaveAttendance);

        btnSaveAttendance.addActionListener(e -> saveAttendanceForAllEmployees());
        btnBack.addActionListener(e -> dispose());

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

        // Determine icon & color based on message type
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

        JLabel lblMessage = new JLabel("<html><body style='width: 250px;'>" + message + "</body></html>");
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
    // UI Helper Methods
    //==========================================

    private JLabel createStatCard(String title, String initialVal, Color accentColor, JPanel parent) {
        ModernCardPanel card = new ModernCardPanel(new BorderLayout(0, 4));
        card.setBackground(COLOR_CARD_BG);
        card.setBorder(new EmptyBorder(12, 15, 12, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_CARD_TITLE);
        lblTitle.setForeground(COLOR_TEXT_MUTED);

        JLabel lblVal = new JLabel(initialVal);
        lblVal.setFont(FONT_CARD_VALUE);
        lblVal.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);

        parent.add(card);
        return lblVal;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 36));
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

    //==========================================
    // Business Logic Methods
    //==========================================


    private void loadEmployeeData() {

        model.setRowCount(0);

        java.sql.Date today = java.sql.Date.valueOf(
                java.time.LocalDate.now()
        );

        // Fetch today's saved attendance
        java.util.HashMap<Integer, Attendance> attendanceMap =
                attendanceDAO.getAttendanceByDate(today);

        for (var employee : employeeDAO.getEmployeeList()) {

            int employeeId = employee.getEmployeeId();

            int leavesTaken = attendanceDAO.getLeavesTakenThisMonth(
                    employeeId
            );

            int leaveLeft = employee.getMonthlyLeaveLimit() - leavesTaken;

            // Check whether attendance already exists
            Attendance savedAttendance = attendanceMap.get(employeeId);

            String status = "Present";
            String reason = "";

            if (savedAttendance != null) {

                status = savedAttendance.getStatus();

                reason = savedAttendance.getLeaveReason();

                if (reason == null) {
                    reason = "";
                }
            }

            model.addRow(new Object[]{

                    employeeId,
                    employee.getEmployeeName(),
                    employee.getDepartment(),
                    status,
                    leaveLeft,
                    reason

            });
        }

        String countText = String.valueOf(model.getRowCount());

        lblTotalEmployee.setText("Total Employees : " + countText);

        valTotalEmployee.setText(countText);

        updateAttendanceSummary();
    }


    private void updateAttendanceSummary() {

        int present = 0;
        int leave = 0;
        int absent = 0;
        int halfDay = 0;

        for (int i = 0; i < model.getRowCount(); i++) {

            String status = model.getValueAt(i, 3).toString();

            switch (status) {

                case "Present":
                    present++;
                    break;

                case "Leave":
                    leave++;
                    break;

                case "Absent":
                    absent++;
                    break;

                case "Half Day":
                    halfDay++;
                    break;
            }
        }

        // Updating original labels
        lblPresent.setText("Present : " + present);
        lblLeave.setText("Leave : " + leave);
        lblAbsent.setText("Absent : " + absent);
        lblHalfDay.setText("Half Day : " + halfDay);

        // Updating modern card value displays
        valPresent.setText(String.valueOf(present));
        valLeave.setText(String.valueOf(leave));
        valAbsent.setText(String.valueOf(absent));
        valHalfDay.setText(String.valueOf(halfDay));

    }

    private void setupStatusColumn() {

        JComboBox<String> statusCombo = new JComboBox<>();

        statusCombo.setFont(FONT_TABLE_CELL);
        statusCombo.setBackground(Color.WHITE);

        statusCombo.addItem("Present");
        statusCombo.addItem("Leave");
        statusCombo.addItem("Absent");
        statusCombo.addItem("Half Day");

        table.getColumnModel()
                .getColumn(3)
                .setCellEditor(
                        new DefaultCellEditor(statusCombo)
                );

    }

    private void registerTableListener() {

        model.addTableModelListener(e -> {

            if (e.getColumn() == 3) {

                int row = e.getFirstRow();

                String status = model.getValueAt(row, 3).toString();

                if (!status.equals("Leave")) {

                    model.setValueAt("", row, 5);

                }

                updateAttendanceSummary();

                model.fireTableRowsUpdated(row, row);

            }

        });

    }

    private void saveAttendanceForAllEmployees() {

        java.sql.Date today =
                java.sql.Date.valueOf(java.time.LocalDate.now());

        ArrayList<Attendance> attendanceList = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {

            int employeeId =
                    Integer.parseInt(model.getValueAt(i, 0).toString());

            // Prevent duplicate attendance
            if (attendanceDAO.isAttendanceMarked(employeeId, today)) {

                showModernDialog(
                        this,
                        "Attendance already marked today for Employee ID : " + employeeId,
                        "Attendance Alert",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            String status = model.getValueAt(i, 3).toString();

            int leaveLeft =
                    Integer.parseInt(model.getValueAt(i, 4).toString());

            Object reasonObj = model.getValueAt(i, 5);

            String reason =
                    reasonObj == null ? "" : reasonObj.toString().trim();

            // Leave validation
            if ("Leave".equals(status)) {

                if (leaveLeft <= 0) {

                    showModernDialog(
                            this,
                            "Employee ID " + employeeId + " has no leave remaining.",
                            "Leave Validation",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                if (reason.isEmpty()) {

                    showModernDialog(
                            this,
                            "Please enter leave reason for Employee ID : " + employeeId,
                            "Reason Required",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }
            }

            Attendance attendance = new Attendance();

            attendance.setEmployeeId(employeeId);
            attendance.setAttendanceDate(today);
            attendance.setStatus(status);
            attendance.setLeaveReason(reason);

            attendanceList.add(attendance);
        }

        if (attendanceDAO.markAttendanceList(attendanceList)) {

            showModernDialog(
                    this,
                    "Attendance Saved Successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadEmployeeData();

        } else {

            showModernDialog(
                    this,
                    "Failed to save attendance.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

}