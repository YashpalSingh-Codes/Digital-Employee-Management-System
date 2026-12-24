package ui;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class EmployeeFrame extends JFrame {

    //==========================================
    // DAO
    //==========================================

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    //==========================================
    // Color Palette & Fonts (Dashboard Theme)
    //==========================================

    private static final Color COLOR_BG = new Color(241, 245, 249);           // Soft slate background
    private static final Color COLOR_CARD_BG = new Color(255, 255, 255);       // Pure White Cards
    private static final Color COLOR_PRIMARY = new Color(30, 41, 59);          // Slate Dark Navy
    private static final Color COLOR_ACCENT = new Color(59, 130, 246);         // Indigo Blue
    private static final Color COLOR_TEXT_DARK = new Color(15, 23, 42);        // Charcoal
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);    // Slate Gray

    private static final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 24);
    private static final Font FONT_LABEL = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_TABLE_CELL = new Font("Segoe UI", Font.PLAIN, 13);

    //==========================================
    // Components
    //==========================================

    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtDesignation;
    private JTextField txtSalary;
    private JTextField txtSearch;
    private JTextField txtFatherName;
    private JTextField txtMotherName;
    private JTextField txtEmergencyContact;
    private JTextField txtEmergencyRelation;

    private JComboBox<String> cmbMaritalStatus;
    private JComboBox<String> cmbGender;
    private JComboBox<String> cmbDepartment;
    private JComboBox<String> cmbFilter;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDeactivate;
    private JButton btnActivate;
    private JButton btnSearch;
    private JButton btnClear;

    private JTable table;
    private DefaultTableModel model;

    private int selectedEmployeeId = -1;

    //==========================================
    // Constructor
    //==========================================

    public EmployeeFrame() {

        setTitle("Employee Management");

        setSize(1100, 750);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeComponents();

        btnActivate.setEnabled(false);

        loadEmployees();

        setVisible(true);

    }

    //==========================================
    // Initialize Components
    //==========================================

    private void initializeComponents() {

        // Main layout container with modern canvas background
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        //------------------------------------------
        // Title Panel (North)
        //------------------------------------------
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Employee Management");
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_TEXT_DARK);
        titlePanel.add(lblTitle);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        //------------------------------------------
        // Form & Buttons Card Container
        //------------------------------------------
        ModernCardPanel topCardPanel = new ModernCardPanel(new BorderLayout(0, 15));
        topCardPanel.setBackground(COLOR_CARD_BG);
        topCardPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Form Grid
        JPanel formGridPanel = new JPanel(new GridBagLayout());
        formGridPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Row 0 ---
        // Employee Name
        JLabel lblName = createStyledLabel("Employee Name");
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGridPanel.add(lblName, gbc);

        txtName = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.35;
        formGridPanel.add(txtName, gbc);

        // Gender
        JLabel lblGender = createStyledLabel("Gender");
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0;
        formGridPanel.add(lblGender, gbc);

        cmbGender = createStyledComboBox(new String[]{"Male", "Female", "Other"});
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.25;
        formGridPanel.add(cmbGender, gbc);

        // Search ID
        JLabel lblSearch = createStyledLabel("Search (ID)");
        gbc.gridx = 4; gbc.gridy = 0; gbc.weightx = 0.0;
        formGridPanel.add(lblSearch, gbc);

        txtSearch = createStyledTextField();
        gbc.gridx = 5; gbc.gridy = 0; gbc.weightx = 0.2;
        formGridPanel.add(txtSearch, gbc);

        // --- Row 1 ---
        // Phone
        JLabel lblPhone = createStyledLabel("Phone");
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGridPanel.add(lblPhone, gbc);

        txtPhone = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.35;
        formGridPanel.add(txtPhone, gbc);

        // Department
        JLabel lblDepartment = createStyledLabel("Department");
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.0;
        formGridPanel.add(lblDepartment, gbc);

        cmbDepartment = createStyledComboBox(new String[]{"HR", "IT", "Finance", "Sales"});
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.25;
        formGridPanel.add(cmbDepartment, gbc);

        // --- Row 2 ---
        // Designation
        JLabel lblDesignation = createStyledLabel("Designation");
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGridPanel.add(lblDesignation, gbc);

        txtDesignation = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.35;
        formGridPanel.add(txtDesignation, gbc);

        // Salary
        JLabel lblSalary = createStyledLabel("Salary");
        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0.0;
        formGridPanel.add(lblSalary, gbc);

        txtSalary = createStyledTextField();
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.25;
        formGridPanel.add(txtSalary, gbc);

        // --- Row 3 ---
        // Father Name
        JLabel lblFather = createStyledLabel("Father Name");
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formGridPanel.add(lblFather, gbc);

        txtFatherName = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.35;
        formGridPanel.add(txtFatherName, gbc);

        // Mother Name
        JLabel lblMother = createStyledLabel("Mother Name");
        gbc.gridx = 2; gbc.gridy = 3; gbc.weightx = 0.0;
        formGridPanel.add(lblMother, gbc);

        txtMotherName = createStyledTextField();
        gbc.gridx = 3; gbc.gridy = 3; gbc.weightx = 0.25;
        formGridPanel.add(txtMotherName, gbc);

        // --- Row 4 ---
        // Marital Status
        JLabel lblMarital = createStyledLabel("Marital Status");
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        formGridPanel.add(lblMarital, gbc);

        cmbMaritalStatus = createStyledComboBox(new String[]{"Single", "Married"});
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.35;
        formGridPanel.add(cmbMaritalStatus, gbc);

        // Emergency Contact
        JLabel lblEmergency = createStyledLabel("Emergency Contact");
        gbc.gridx = 2; gbc.gridy = 4; gbc.weightx = 0.0;
        formGridPanel.add(lblEmergency, gbc);

        txtEmergencyContact = createStyledTextField();
        gbc.gridx = 3; gbc.gridy = 4; gbc.weightx = 0.25;
        formGridPanel.add(txtEmergencyContact, gbc);

        // --- Row 5 ---
        // Emergency Relation
        JLabel lblRelation = createStyledLabel("Emergency Relation");
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        formGridPanel.add(lblRelation, gbc);

        txtEmergencyRelation = createStyledTextField();
        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 0.35;
        formGridPanel.add(txtEmergencyRelation, gbc);

        topCardPanel.add(formGridPanel, BorderLayout.CENTER);

        //------------------------------------------
        // Buttons Bar
        //------------------------------------------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setOpaque(false);

        btnAdd = createStyledButton("Add", COLOR_ACCENT, Color.WHITE);
        btnUpdate = createStyledButton("Update", COLOR_PRIMARY, Color.WHITE);
        btnDeactivate = createStyledButton("Deactivate", new Color(239, 68, 68), Color.WHITE);
        btnActivate = createStyledButton("Activate", new Color(16, 185, 129), Color.WHITE);
        btnSearch = createStyledButton("Search", COLOR_PRIMARY, Color.WHITE);
        btnClear = createStyledButton("Clear", new Color(226, 232, 240), COLOR_TEXT_DARK);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDeactivate);
        buttonPanel.add(btnActivate);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnClear);

        topCardPanel.add(buttonPanel, BorderLayout.SOUTH);

        //------------------------------------------
        // Table Panel Area
        //------------------------------------------
        ModernCardPanel tableCardPanel = new ModernCardPanel(new BorderLayout(0, 10));
        tableCardPanel.setBackground(COLOR_CARD_BG);
        tableCardPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Filter Bar (Header of Table Card)
        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Employee Records");
        lblTableTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 16));
        lblTableTitle.setForeground(COLOR_TEXT_DARK);
        tableHeaderBar.add(lblTableTitle, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filterPanel.setOpaque(false);

        JLabel lblShow = createStyledLabel("Show :");
        cmbFilter = createStyledComboBox(new String[]{"All", "Active", "Inactive"});
        cmbFilter.setPreferredSize(new Dimension(110, 30));

        filterPanel.add(lblShow);
        filterPanel.add(cmbFilter);
        tableHeaderBar.add(filterPanel, BorderLayout.EAST);

        tableCardPanel.add(tableHeaderBar, BorderLayout.NORTH);

        // Table Setup
        model = new DefaultTableModel() {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;

            }

        };

        model.setColumnIdentifiers(new String[]{
                "ID",
                "Name",
                "Gender",
                "Phone",
                "Department",
                "Designation",
                "Salary",
                "Status",
                "Emergency Contact"
        });

        table = new JTable(model);
        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );
        table.setFont(FONT_TABLE_CELL);
        table.setRowHeight(32);
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(COLOR_TEXT_DARK);
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setReorderingAllowed(false);
        table.setShowVerticalLines(false);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        centerRenderer.setBorder(
                new EmptyBorder(0,8,0,8)
        );

        table.getColumnModel()
                .getColumn(0)
                .setCellRenderer(centerRenderer);

        // Table Header Styling
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(FONT_TABLE_HEADER);
        tableHeader.setOpaque(false);
        tableHeader.setBackground(COLOR_CARD_BG);
        tableHeader.setForeground(COLOR_TEXT_MUTED);
        tableHeader.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) tableHeader.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Add padding to table cell renderers
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_CARD_BG);

        tableCardPanel.add(scrollPane, BorderLayout.CENTER);

        // Adding top and table panels into main layout
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setOpaque(false);
        centerContainer.add(topCardPanel, BorderLayout.NORTH);
        centerContainer.add(tableCardPanel, BorderLayout.CENTER);

        mainPanel.add(centerContainer, BorderLayout.CENTER);

        //------------------------------------------
        // Row Selection
        //------------------------------------------

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int row = table.getSelectedRow();

                if(row == -1)
                    return;

                selectedEmployeeId = Integer.parseInt(
                        model.getValueAt(row,0).toString()
                );

                Object statusObj = model.getValueAt(row, 7);
                String status = statusObj == null ? "" : statusObj.toString();

                if (status.equalsIgnoreCase("Active")) {

                    btnActivate.setEnabled(false);
                    btnDeactivate.setEnabled(true);

                } else {

                    btnActivate.setEnabled(true);
                    btnDeactivate.setEnabled(false);

                }

                txtName.setText(
                        model.getValueAt(row,1) == null ? "" : model.getValueAt(row,1).toString()
                );

                txtName.setText(
                        model.getValueAt(row,2) == null ? "" : model.getValueAt(row,2).toString()
                );

                txtName.setText(
                        model.getValueAt(row,3) == null ? "" : model.getValueAt(row,3).toString()
                );

                txtName.setText(
                        model.getValueAt(row,4) == null ? "" : model.getValueAt(row,4).toString()
                );

                txtName.setText(
                        model.getValueAt(row,5) == null ? "" : model.getValueAt(row,5).toString()
                );

                txtName.setText(
                        model.getValueAt(row,6) == null ? "" : model.getValueAt(row,6).toString()
                );

                Employee employee = employeeDAO.searchEmployee(selectedEmployeeId);

                if (employee != null) {

                    txtFatherName.setText(
                            employee.getFatherName() == null ? "" : employee.getFatherName()
                    );

                    txtMotherName.setText(
                            employee.getMotherName() == null ? "" : employee.getMotherName()
                    );

                    cmbMaritalStatus.setSelectedItem(
                            employee.getMaritalStatus() == null ? "Single" : employee.getMaritalStatus()
                    );

                    txtEmergencyContact.setText(
                            employee.getEmergencyContact() == null ? "" : employee.getEmergencyContact()
                    );

                    txtEmergencyRelation.setText(
                            employee.getEmergencyRelation() == null ? "" : employee.getEmergencyRelation()
                    );
                }

            }

        });

        //------------------------------------------
        // Button Events
        //------------------------------------------

        btnAdd.addActionListener(e -> addEmployee());

        btnUpdate.addActionListener(e -> updateEmployee());

        btnActivate.addActionListener(e -> activateEmployee());

        btnDeactivate.addActionListener(e -> deactivateEmployee());

        btnSearch.addActionListener(e -> searchEmployee());

        btnClear.addActionListener(e -> clearFields());

        cmbFilter.addActionListener(e -> loadEmployees());

        add(mainPanel);

    }

    //==========================================
    // Modern Custom Dialog Helpers
    //==========================================

    private void showModernMessageDialog(Component parent, String message, String title, int messageType) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernCardPanel contentPanel = new ModernCardPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        String iconText = "ℹ";
        Color accentColor = COLOR_ACCENT;

        if (messageType == JOptionPane.ERROR_MESSAGE) {
            iconText = "⚠";
            accentColor = new Color(239, 68, 68);
        } else if (messageType == JOptionPane.INFORMATION_MESSAGE) {
            iconText = "✔";
            accentColor = new Color(16, 185, 129);
        }

        JLabel lblIcon = new JLabel(iconText, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(accentColor);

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

    private int showModernConfirmDialog(Component parent, String message, String title) {
        final int[] result = {JOptionPane.NO_OPTION};
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), title, true);
        dialog.setUndecorated(true);

        ModernCardPanel contentPanel = new ModernCardPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(COLOR_CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblIcon = new JLabel("❓", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(COLOR_ACCENT);

        JLabel lblMessage = new JLabel("<html><body style='width: 250px;'>" + message + "</body></html>");
        lblMessage.setFont(FONT_TABLE_CELL);
        lblMessage.setForeground(COLOR_TEXT_DARK);

        JPanel bodyPanel = new JPanel(new BorderLayout(12, 0));
        bodyPanel.setOpaque(false);
        bodyPanel.add(lblIcon, BorderLayout.WEST);
        bodyPanel.add(lblMessage, BorderLayout.CENTER);

        JButton btnYes = createStyledButton("Yes", COLOR_ACCENT, Color.WHITE);
        JButton btnNo = createStyledButton("No", new Color(226, 232, 240), COLOR_TEXT_DARK);
        btnYes.setPreferredSize(new Dimension(80, 32));
        btnNo.setPreferredSize(new Dimension(80, 32));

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

    //==========================================
    // UI Factory Helper Methods
    //==========================================

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(COLOR_TEXT_MUTED);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(FONT_INPUT);
        textField.setPreferredSize(new Dimension(0, 32));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        return textField;
    }

    private <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> comboBox = new JComboBox<>(items);
        comboBox.setFont(FONT_INPUT);
        comboBox.setPreferredSize(new Dimension(0, 32));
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
        button.setPreferredSize(new Dimension(105, 34));
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return button;
    }

    //==========================================
    // Custom Modern Card Panel
    //==========================================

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
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        }
    }

    //==========================================
    // Clear Fields
    //==========================================

    private void clearFields() {

        txtName.setText("");
        txtPhone.setText("");
        txtDesignation.setText("");
        txtSalary.setText("");
        txtSearch.setText("");
        txtFatherName.setText("");
        txtMotherName.setText("");
        txtEmergencyContact.setText("");
        txtEmergencyRelation.setText("");

        cmbGender.setSelectedIndex(0);
        cmbDepartment.setSelectedIndex(0);
        cmbMaritalStatus.setSelectedIndex(0);

        selectedEmployeeId = -1;

        table.clearSelection();

        btnActivate.setEnabled(false);
        btnDeactivate.setEnabled(true);
    }

    //==========================================
    // Load Employees
    //==========================================

    private void loadEmployees() {

        model.setRowCount(0);

        ArrayList<Employee> employeeList;

        String filter =
                cmbFilter.getSelectedItem().toString();

        switch (filter) {

            case "Active":

                employeeList =
                        employeeDAO.getActiveEmployeeList();

                break;

            case "Inactive":

                employeeList =
                        employeeDAO.getInactiveEmployeeList();

                break;

            default:

                employeeList =
                        employeeDAO.getAllEmployees();

        }

        for (Employee employee : employeeList) {

            model.addRow(new Object[]{

                    employee.getEmployeeId(),
                    employee.getEmployeeName(),
                    employee.getGender(),
                    employee.getPhone(),
                    employee.getDepartment(),
                    employee.getDesignation(),
                    employee.getSalary(),
                    employee.getEmploymentStatus(),
                    employee.getEmergencyContact()

            });

        }

    }

    //==========================================
    // Add Employee
    //==========================================

    private void addEmployee() {

        if(txtName.getText().trim().isEmpty()){

            showModernMessageDialog(
                    this,
                    "Employee Name is required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;

        }

        if (txtPhone.getText().trim().isEmpty()) {

            showModernMessageDialog(
                    this,
                    "Phone Number is required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;

        }

        Employee employee = new Employee();

        employee.setEmployeeName(
                txtName.getText().trim()
        );

        employee.setGender(
                cmbGender.getSelectedItem().toString()
        );

        employee.setPhone(
                txtPhone.getText().trim()
        );

        employee.setDepartment(
                cmbDepartment.getSelectedItem().toString()
        );

        employee.setDesignation(
                txtDesignation.getText().trim()
        );

        try{

            employee.setSalary(

                    Double.parseDouble(
                            txtSalary.getText().trim()
                    )

            );

        }

        catch(NumberFormatException exception){

            showModernMessageDialog(
                    this,
                    "Please enter a valid salary.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;

        }

        employee.setFatherName(
                txtFatherName.getText().trim()
        );

        employee.setMotherName(
                txtMotherName.getText().trim()
        );

        employee.setMaritalStatus(
                cmbMaritalStatus.getSelectedItem().toString()
        );

        employee.setEmergencyContact(
                txtEmergencyContact.getText().trim()
        );

        employee.setEmergencyRelation(
                txtEmergencyRelation.getText().trim()
        );

        boolean success =
                employeeDAO.addEmployee(employee);

        if(success){

            showModernMessageDialog(
                    this,
                    "Employee Added Successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

            loadEmployees();

        }

        else{

            showModernMessageDialog(
                    this,
                    "Unable to add employee.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    //==========================================
    // Update Employee
    //==========================================

    private void updateEmployee() {

        if (selectedEmployeeId == -1) {

            showModernMessageDialog(
                    this,
                    "Please select an employee first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (txtPhone.getText().trim().isEmpty()) {

            showModernMessageDialog(
                    this,
                    "Phone Number is required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;

        }

        Employee employee = new Employee();

        employee.setEmployeeId(selectedEmployeeId);
        employee.setEmployeeName(txtName.getText().trim());
        employee.setGender(cmbGender.getSelectedItem().toString());
        employee.setPhone(txtPhone.getText().trim());
        employee.setDepartment(cmbDepartment.getSelectedItem().toString());
        employee.setDesignation(txtDesignation.getText().trim());

        try {

            employee.setSalary(
                    Double.parseDouble(txtSalary.getText().trim())
            );

        } catch (NumberFormatException e) {

            showModernMessageDialog(
                    this,
                    "Please enter a valid salary.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        employee.setFatherName(
                txtFatherName.getText().trim()
        );

        employee.setMotherName(
                txtMotherName.getText().trim()
        );

        employee.setMaritalStatus(
                cmbMaritalStatus.getSelectedItem().toString()
        );

        employee.setEmergencyContact(
                txtEmergencyContact.getText().trim()
        );

        employee.setEmergencyRelation(
                txtEmergencyRelation.getText().trim()
        );

        if (employeeDAO.updateEmployee(employee)) {

            showModernMessageDialog(
                    this,
                    "Employee Updated Successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadEmployees();

            clearFields();

        } else {

            showModernMessageDialog(
                    this,
                    "Unable to update employee.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    //==========================================
    // Deactivate Employee
    //==========================================

    private void deactivateEmployee() {
        if (selectedEmployeeId == -1) {

            showModernMessageDialog(
                    this,
                    "Please select an employee first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;

        }

        int option = showModernConfirmDialog(
                this,
                "Are you sure you want to deactivate this employee?",
                "Deactivate Employee"
        );

        if (option == JOptionPane.YES_OPTION) {

            if (employeeDAO.deactivateEmployee(
                    selectedEmployeeId,
                    new java.sql.Date(System.currentTimeMillis()),
                    "Employee Removed")) {

                showModernMessageDialog(
                        this,
                        "Employee Deactivated Successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadEmployees();

                clearFields();

            } else {

                showModernMessageDialog(
                        this,
                        "Unable to deactivate employee.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            }

        }

    }

    //==========================================
    // Activate Employee
    //==========================================

    private void activateEmployee() {

        if (selectedEmployeeId == -1) {

            showModernMessageDialog(
                    this,
                    "Please select an employee first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int option = showModernConfirmDialog(
                this,
                "Activate this employee?",
                "Activate Employee"
        );

        if (option == JOptionPane.YES_OPTION) {

            if (employeeDAO.reactivateEmployee(selectedEmployeeId)) {

                showModernMessageDialog(
                        this,
                        "Employee Activated Successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadEmployees();

                clearFields();

            } else {

                showModernMessageDialog(
                        this,
                        "Unable to activate employee.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            }

        }

    }

    //==========================================
    // Search Employee
    //==========================================

    private void searchEmployee() {

        if (txtSearch.getText().trim().isEmpty()) {

            showModernMessageDialog(
                    this,
                    "Enter Employee ID.",
                    "Search Input",
                    JOptionPane.WARNING_MESSAGE
            );

            return;

        }

        try {

            int employeeId =
                    Integer.parseInt(txtSearch.getText().trim());

            Employee employee =
                    employeeDAO.searchEmployee(employeeId);

            if (employee == null) {

                showModernMessageDialog(
                        this,
                        "Employee not found.",
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return;

            }

            selectedEmployeeId = employee.getEmployeeId();

            for (int i = 0; i < table.getRowCount(); i++) {

                if (((Integer) model.getValueAt(i, 0)) == employeeId) {

                    table.setRowSelectionInterval(i, i);

                    table.scrollRectToVisible(
                            table.getCellRect(i, 0, true)
                    );

                    break;

                }

            }

            if (employee.getEmploymentStatus().equalsIgnoreCase("Active")) {

                btnActivate.setEnabled(false);
                btnDeactivate.setEnabled(true);

            } else {

                btnActivate.setEnabled(true);
                btnDeactivate.setEnabled(false);

            }

            txtName.setText(employee.getEmployeeName());

            cmbGender.setSelectedItem(employee.getGender());

            txtPhone.setText(employee.getPhone());

            cmbDepartment.setSelectedItem(employee.getDepartment());

            txtDesignation.setText(employee.getDesignation());

            txtSalary.setText(
                    String.valueOf(employee.getSalary())
            );

            txtFatherName.setText(
                    employee.getFatherName()
            );

            txtMotherName.setText(
                    employee.getMotherName()
            );

            cmbMaritalStatus.setSelectedItem(
                    employee.getMaritalStatus()
            );

            txtEmergencyContact.setText(
                    employee.getEmergencyContact()
            );

            txtEmergencyRelation.setText(
                    employee.getEmergencyRelation()
            );

        }

        catch (NumberFormatException e) {

            showModernMessageDialog(
                    this,
                    "Employee ID must be numeric.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

}