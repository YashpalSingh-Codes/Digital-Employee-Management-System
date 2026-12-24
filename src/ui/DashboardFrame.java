package ui;

import model.Employee;
import dao.AttendanceDAO;
import dao.EmployeeDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private JPanel sidebarPanel;
    private JPanel mainContentArea;
    private JLabel lblTotalEmployees;
    private JLabel lblActiveEmployees;
    private JLabel lblInactiveEmployees;
    private JLabel lblPresentToday;
    private JLabel lblAbsentToday;
    private JButton btnEmployee, btnAttendance, btnReports, btnLogout, btnAbout;
    private JTable employeeTable;

    private EmployeeDAO employeeDAO;
    private AttendanceDAO attendanceDAO;

    // Define consistent colors and fonts
    private static final Color COLOR_BG = new Color(241, 245, 249);
    private static final Color COLOR_CARD_BG = new Color(255, 255, 255);
    private static final Color COLOR_SIDEBAR = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_SIDEBAR = new Color(241, 245, 249);
    private static final Color COLOR_HOVER_SIDEBAR = new Color(47, 63, 90);
    private static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_CARD_ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color COLOR_CARD_ACCENT_GREEN = new Color(16, 185, 129);
    private static final Color COLOR_CARD_ACCENT_RED = new Color(239, 68, 68);

    private static final Font FONT_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 28);
    private static final Font FONT_SIDEBAR = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_CARD_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 16);
    private static final Font FONT_CARD_VALUE = new Font("Segoe UI Bold", Font.PLAIN, 48);
    private static final Font FONT_TABLE_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 14);
    private static final Font FONT_TABLE_CELL = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);

    public DashboardFrame() {
        employeeDAO = new EmployeeDAO();
        attendanceDAO = new AttendanceDAO();

        setTitle("Digital Employee Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                int option = showModernConfirmDialog(
                        DashboardFrame.this,
                        "Exit Application?",
                        "Confirmation"
                );

                if (option == JOptionPane.YES_OPTION) {

                    System.exit(0);

                }

            }

        });

        setMinimumSize(new Dimension(1000, 600));

        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        initializeUI();
        refreshDashboard();
        setVisible(true);
    }

    private void initializeUI() {
        add(createSidebarPanel(), BorderLayout.WEST);
        add(createMainContentArea(), BorderLayout.CENTER);
        setupActionListeners();
    }

    // ======================================
    // Sidebar Panel
    // ======================================
    private JPanel createSidebarPanel() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new GridBagLayout());
        sidebarPanel.setBackground(COLOR_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(new EmptyBorder(30, 15, 20, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 12, 0); // Spacing below buttons

        // Employee Management Button
        btnEmployee = createSidebarButton("Employees");

        sidebarPanel.add(btnEmployee, gbc);

        btnAttendance = createSidebarButton("Attendance");
        sidebarPanel.add(btnAttendance, gbc);

        btnReports = createSidebarButton("Reports");
        sidebarPanel.add(btnReports, gbc);

        btnAbout = createSidebarButton("About");
        sidebarPanel.add(btnAbout, gbc);

        // Push everything below to the bottom
        gbc.weighty = 1.0;
        sidebarPanel.add(Box.createGlue(), gbc);

        // Logout Button
        gbc.weighty = 0.0;
        btnLogout = createSidebarButton("Logout");
        sidebarPanel.add(btnLogout, gbc);

        return sidebarPanel;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton("<html><nobr>" + text + "</nobr></html>");
        button.setFont(FONT_SIDEBAR);
        button.setForeground(COLOR_TEXT_SIDEBAR);
        button.setBackground(COLOR_SIDEBAR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 15, 12, 15));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_HOVER_SIDEBAR);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(COLOR_SIDEBAR);
            }
        });

        return button;
    }

    // ======================================
    // Main Content Area
    // ======================================
    private JPanel createMainContentArea() {
        mainContentArea = new JPanel(new GridBagLayout());
        mainContentArea.setOpaque(false);
        mainContentArea.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Header and Cards Panel
        JPanel cardsContainer = new JPanel(new GridLayout(1, 5, 20, 0));
        cardsContainer.setOpaque(false);

        lblTotalEmployees = createCompactCard(
                "Total Employees",
                "0",
                COLOR_CARD_ACCENT_BLUE,
                "👥",
                cardsContainer
        );

        lblActiveEmployees = createCompactCard(
                "Active",
                "0",
                new Color(34, 197, 94),
                "✔",
                cardsContainer
        );

        lblInactiveEmployees = createCompactCard(
                "Inactive",
                "0",
                new Color(249, 115, 22),
                "✖",
                cardsContainer
        );

        lblPresentToday = createCompactCard(
                "Present Today",
                "0",
                COLOR_CARD_ACCENT_GREEN,
                "📅",
                cardsContainer
        );

        lblAbsentToday = createCompactCard(
                "Absent Today",
                "0",
                COLOR_CARD_ACCENT_RED,
                "🚫",
                cardsContainer
        );

        gbc.gridy = 0;
        mainContentArea.add(cardsContainer, gbc);

        // Employee List Panel
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(25, 0, 0, 0); // Space above the table panel
        mainContentArea.add(createEmployeeListPanel(), gbc);

        return mainContentArea;
    }

    // ======================================
    // Compact Card Component
    // ======================================
    private JLabel createCompactCard(String title, String value, Color accentColor, String iconText, JPanel container) {
        ModernPanel cardPanel = new ModernPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setAccentBarColor(accentColor);
        cardPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;

        // Title Row (Icon + Text)
        gbc.gridy = 0;
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titlePanel.setOpaque(false);
        JLabel lblIcon = new JLabel(iconText);
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        lblIcon.setForeground(accentColor);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_CARD_TITLE);
        lblTitle.setForeground(COLOR_TEXT_PRIMARY);
        titlePanel.add(lblIcon);
        titlePanel.add(lblTitle);
        cardPanel.add(titlePanel, gbc);

        // Value Row
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(FONT_CARD_VALUE);
        lblValue.setForeground(COLOR_TEXT_PRIMARY);
        cardPanel.add(lblValue, gbc);

        container.add(cardPanel);
        return lblValue;
    }

    // ======================================
    // Employee List Panel
    // ======================================
    private JPanel createEmployeeListPanel() {
        ModernPanel panel = new ModernPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Table Header Label
        JLabel tableHeaderLabel = new JLabel("Recent Employee Activity");
        tableHeaderLabel.setFont(FONT_HEADER);
        tableHeaderLabel.setForeground(COLOR_TEXT_PRIMARY);
        tableHeaderLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(tableHeaderLabel, BorderLayout.NORTH);

        // Define Table Columns
        String[] columnNames = {
                "ID",
                "Employee",
                "Department",
                "Status"
        };
        Object[][] data = {};
        DefaultTableModel tableModel = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);

        employeeTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        employeeTable.setFont(FONT_TABLE_CELL);
        employeeTable.setRowHeight(35);
        employeeTable.getTableHeader().setReorderingAllowed(false);
        employeeTable.setIntercellSpacing(new Dimension(0, 0));
        employeeTable.setSelectionBackground(new Color(230, 240, 255));
        employeeTable.setGridColor(new Color(230, 230, 230));

        // Style Table Header
        JTableHeader tableHeader = employeeTable.getTableHeader();
        tableHeader.setFont(FONT_TABLE_HEADER);
        tableHeader.setOpaque(false);
        tableHeader.setBackground(Color.WHITE);
        tableHeader.setForeground(new Color(100, 116, 139));
        ((DefaultTableCellRenderer) tableHeader.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Add padding to cells
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        employeeTable.setDefaultRenderer(Object.class, cellRenderer);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        centerRenderer.setBorder(
                new EmptyBorder(0,10,0,10)
        );

        employeeTable.getColumnModel()
                .getColumn(0)
                .setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ======================================
    // Custom Rounded Panel Class
    // ======================================
    static class ModernPanel extends JPanel {
        private Color accentBarColor;

        public ModernPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public void setAccentBarColor(Color color) {
            this.accentBarColor = color;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw Rounded Panel Background
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            // Draw Accent Bar if Color is Set
            if (accentBarColor != null) {
                g2d.setColor(accentBarColor);
                g2d.fillRoundRect(0, 0, 6, getHeight(), 20, 20); // Accent Bar
            }
        }
    }

    // ======================================
    // Modern Custom Dialog Helpers
    // ======================================

    private void showModernMessageDialog(Component parent, String message, String title, int messageType) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernPanel contentPanel = new ModernPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        String iconText = "ℹ";
        Color accentColor = COLOR_CARD_ACCENT_BLUE;

        if (messageType == JOptionPane.ERROR_MESSAGE) {
            iconText = "⚠";
            accentColor = COLOR_CARD_ACCENT_RED;
        } else if (messageType == JOptionPane.INFORMATION_MESSAGE) {
            iconText = "✔";
            accentColor = COLOR_CARD_ACCENT_GREEN;
        }

        JLabel lblIcon = new JLabel(iconText, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(accentColor);

        JLabel lblMessage = new JLabel("<html><body style='width: 280px;'>" + message.replace("\n", "<br>") + "</body></html>");
        lblMessage.setFont(FONT_TABLE_CELL);
        lblMessage.setForeground(COLOR_TEXT_PRIMARY);

        JPanel bodyPanel = new JPanel(new BorderLayout(12, 0));
        bodyPanel.setOpaque(false);
        bodyPanel.add(lblIcon, BorderLayout.WEST);
        bodyPanel.add(lblMessage, BorderLayout.CENTER);

        JButton btnOk = createDialogButton("OK", COLOR_SIDEBAR, Color.WHITE);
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

    private int showModernConfirmDialog(Component parent, String message, String title) {
        final int[] result = {JOptionPane.NO_OPTION};
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernPanel contentPanel = new ModernPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblIcon = new JLabel("❓", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(COLOR_CARD_ACCENT_BLUE);

        JLabel lblMessage = new JLabel("<html><body style='width: 250px;'>" + message + "</body></html>");
        lblMessage.setFont(FONT_TABLE_CELL);
        lblMessage.setForeground(COLOR_TEXT_PRIMARY);

        JPanel bodyPanel = new JPanel(new BorderLayout(12, 0));
        bodyPanel.setOpaque(false);
        bodyPanel.add(lblIcon, BorderLayout.WEST);
        bodyPanel.add(lblMessage, BorderLayout.CENTER);

        JButton btnYes = createDialogButton("Yes", COLOR_CARD_ACCENT_BLUE, Color.WHITE);
        JButton btnNo = createDialogButton("No", new Color(226, 232, 240), COLOR_TEXT_PRIMARY);

        btnYes.addActionListener(e -> {
            result[0] = JOptionPane.YES_OPTION;
            dialog.dispose();
        });

        btnNo.addActionListener(e -> {
            result[0] = JOptionPane.NO_OPTION;
            dialog.dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnNo);
        buttonPanel.add(btnYes);

        contentPanel.add(bodyPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }

    private int showModernOptionDialog(Component parent, String message, String title, String[] options) {
        final int[] selected = {-1};
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernPanel contentPanel = new ModernPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblTitle = new JLabel(message);
        lblTitle.setFont(FONT_CARD_TITLE);
        lblTitle.setForeground(COLOR_TEXT_PRIMARY);

        JPanel buttonPanel = new JPanel(new GridLayout(options.length, 1, 0, 10));
        buttonPanel.setOpaque(false);

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            Color bg = (i == options.length - 1) ? new Color(226, 232, 240) : COLOR_SIDEBAR;
            Color fg = (i == options.length - 1) ? COLOR_TEXT_PRIMARY : Color.WHITE;

            JButton btnOption = createDialogButton(options[i], bg, fg);
            btnOption.addActionListener(e -> {
                selected[0] = index;
                dialog.dispose();
            });
            buttonPanel.add(btnOption);
        }

        contentPanel.add(lblTitle, BorderLayout.NORTH);
        contentPanel.add(buttonPanel, BorderLayout.CENTER);

        dialog.setContentPane(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return selected[0];
    }

    private JButton createDialogButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 34));
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return button;
    }

    // ======================================
    // Action Listeners and Logic
    // ======================================

    private void setupActionListeners() {
        btnEmployee.addActionListener(e -> openEmployeeModule());

        btnAttendance.addActionListener(e -> openAttendanceModule());

        btnReports.addActionListener(e -> {

            String[] options = {

                    "Employee Report",
                    "Attendance Report",
                    "Cancel"

            };

            int choice = showModernOptionDialog(
                    this,
                    "Select Report",
                    "Reports",
                    options
            );

            switch (choice) {

                case 0:

                    EmployeeReportFrame frame = new EmployeeReportFrame();

                    frame.addWindowListener(new java.awt.event.WindowAdapter() {

                        @Override
                        public void windowClosed(java.awt.event.WindowEvent e) {

                            refreshDashboard();

                        }

                    });

                    break;

                case 1:

                    AttendanceReportFrame frame1 =
                            new AttendanceReportFrame();

                    frame1.addWindowListener(new java.awt.event.WindowAdapter() {

                        @Override
                        public void windowClosed(java.awt.event.WindowEvent e) {

                            refreshDashboard();

                        }

                    });

                    break;

                default:

                    break;

            }

        });

        btnLogout.addActionListener(e -> {
            int choice = showModernConfirmDialog(this, "Do you really want to logout?", "Logout");
            if(choice == JOptionPane.YES_OPTION){
                dispose();
                new LoginFrame();
            }
        });

        btnAbout.addActionListener(e -> {

            showModernMessageDialog(

                    this,

                    "Digital Employee Management System\n\n"
                            + "Version : 1.0\n"
                            + "Developed By : Yashpal Singh\n"
                            + "Technology : Java Swing + JDBC + MySQL",

                    "About",

                    JOptionPane.INFORMATION_MESSAGE

            );

        });

    }

    public void refreshDashboard() {

        try {

            lblTotalEmployees.setText(
                    String.valueOf(employeeDAO.getTotalEmployees())
            );

            lblActiveEmployees.setText(
                    String.valueOf(employeeDAO.getActiveEmployees())
            );

            lblInactiveEmployees.setText(
                    String.valueOf(employeeDAO.getInactiveEmployees())
            );

            lblPresentToday.setText(
                    String.valueOf(attendanceDAO.getPresentCountToday())
            );

            lblAbsentToday.setText(
                    String.valueOf(attendanceDAO.getAbsentCountToday())
            );

            // Refresh
            loadEmployeeTable();

        } catch (Exception e) {

            e.printStackTrace();

            showModernMessageDialog(
                    this,
                    "Unable to load dashboard data.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    private void loadEmployeeTable() {

        DefaultTableModel model =
                (DefaultTableModel) employeeTable.getModel();

        model.setRowCount(0);

        for (Employee employee : employeeDAO.getAllEmployees()) {

            model.addRow(new Object[]{

                    employee.getEmployeeId(),
                    employee.getEmployeeName(),
                    employee.getDepartment(),
                    employee.getEmploymentStatus()

            });

        }

    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            refreshDashboard();
        }
    }

    private void openEmployeeModule() {
        EmployeeFrame employeeFrame = new EmployeeFrame();
        employeeFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshDashboard();
            }
        });
        employeeFrame.setVisible(true);
    }

    private void openAttendanceModule() {
        AttendanceFrame attendanceFrame = new AttendanceFrame();
        attendanceFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshDashboard();
            }
        });
        attendanceFrame.setVisible(true);
    }

    public void updateDashboard() {
        refreshDashboard();
        revalidate();
        repaint();
    }

    @Override
    public void toFront() {
        super.toFront();
        refreshDashboard();
    }
}