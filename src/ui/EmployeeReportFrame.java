package ui;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.io.File;
import java.io.FileOutputStream;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class EmployeeReportFrame extends JFrame {

    //==========================================
    // Color Palette & Fonts (Dashboard Theme)
    //==========================================

    private static final Color COLOR_BG = new Color(241, 245, 249);           // Soft slate background
    private static final Color COLOR_CARD_BG = new Color(255, 255, 255);       // Pure White Cards
    private static final Color COLOR_PRIMARY = new Color(30, 41, 59);          // Slate Dark Navy
    private static final Color COLOR_ACCENT_BLUE = new Color(59, 130, 246);    // Indigo Blue
    private static final Color COLOR_ACCENT_GREEN = new Color(16, 185, 129);   // Emerald Green
    private static final Color COLOR_ACCENT_RED = new Color(239, 68, 68);      // Rose Red
    private static final Color COLOR_TEXT_DARK = new Color(15, 23, 42);        // Charcoal
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);    // Slate Gray

    private static final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 22);
    private static final Font FONT_LABEL = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);

    //==========================================
    // Components
    //==========================================

    private JLabel lblTitle;
    private JLabel lblReportType;

    private JComboBox<String> cmbReportType;

    private JButton btnGeneratePDF;
    private JButton btnBack;

    private EmployeeDAO employeeDAO;

    //==========================================
    // Constructor
    //==========================================

    public EmployeeReportFrame() {

        employeeDAO = new EmployeeDAO();

        setTitle("Employee Report");

        setSize(520, 340);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setResizable(false);

        initializeComponents();

        setVisible(true);
    }

    //==========================================
    // Initialize Components
    //==========================================

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Modern Card Container
        ModernCardPanel cardPanel = new ModernCardPanel(new BorderLayout(0, 20));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Title Area
        lblTitle = new JLabel("EMPLOYEE REPORT", SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_TEXT_DARK);

        cardPanel.add(lblTitle, BorderLayout.NORTH);

        // Form Grid
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblReportType = new JLabel("Report Type :");
        lblReportType.setFont(FONT_LABEL);
        lblReportType.setForeground(COLOR_TEXT_MUTED);

        cmbReportType = new JComboBox<>();
        cmbReportType.setFont(FONT_INPUT);
        cmbReportType.setBackground(Color.WHITE);
        cmbReportType.setPreferredSize(new Dimension(200, 36));

        cmbReportType.addItem("All Employees");
        cmbReportType.addItem("Active Employees");
        cmbReportType.addItem("Inactive Employees");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(lblReportType, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        formPanel.add(cmbReportType, gbc);

        cardPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons Bar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        btnGeneratePDF = createStyledButton("Generate PDF", COLOR_ACCENT_GREEN, Color.WHITE);
        btnBack = createStyledButton("Back", new Color(226, 232, 240), COLOR_TEXT_DARK);

        btnGeneratePDF.setPreferredSize(new Dimension(140, 36));
        btnBack.setPreferredSize(new Dimension(100, 36));

        buttonPanel.add(btnGeneratePDF);
        buttonPanel.add(btnBack);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // Event Listeners
        btnGeneratePDF.addActionListener(e -> generateEmployeeReport());
        btnBack.addActionListener(e -> dispose());

        add(mainPanel);

    }

    //==========================================
    // Modern Custom Dialog Helper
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
        Color accentColor = COLOR_ACCENT_BLUE;

        if (messageType == JOptionPane.ERROR_MESSAGE) {
            iconText = "⚠";
            accentColor = COLOR_ACCENT_RED;
        } else if (messageType == JOptionPane.INFORMATION_MESSAGE) {
            iconText = "✔";
            accentColor = COLOR_ACCENT_GREEN;
        }

        JLabel lblIcon = new JLabel(iconText, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIcon.setForeground(accentColor);
        lblIcon.setPreferredSize(new Dimension(36, 36));

        JLabel lblMessage = new JLabel("<html><body style='width: 250px;'>" + message.replace("\n", "<br>") + "</body></html>");
        lblMessage.setFont(FONT_INPUT);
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

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        }
    }

    //==========================================
    // Business Logic Methods
    //==========================================

    private void generateEmployeeReport() {

        String reportType = (String) cmbReportType.getSelectedItem();

        ArrayList<Employee> employeeList;

        if (reportType.equals("All Employees")) {

            employeeList = employeeDAO.getAllEmployees();

        } else if (reportType.equals("Active Employees")) {

            employeeList = employeeDAO.getActiveEmployeeList();

        } else {

            employeeList = employeeDAO.getInactiveEmployeeList();

        }

        if (employeeList.isEmpty()) {

            showModernMessageDialog(
                    this,
                    "No employee records found.",
                    "Report Warning",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        createPDF(employeeList, reportType);

    }

    private void createPDF(ArrayList<Employee> employeeList,
                           String reportType) {

        try {

            Document document = new Document();

            File folder = new File("Reports/Employee");

            if (!folder.exists()) {

                folder.mkdirs();

            }

            String fileName =
                    reportType.replace(" ", "_") + "_Report.pdf";

            File pdfFile = new File(folder, fileName);

            PdfWriter.getInstance(
                    document,
                    new FileOutputStream(pdfFile)
            );

            document.open();

            // ======================================
            // Company Title
            // ======================================

            com.itextpdf.text.Font titleFont =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            18,
                            com.itextpdf.text.Font.BOLD
                    );

            Paragraph title = new Paragraph(
                    "DIGITAL EMPLOYEE MANAGEMENT SYSTEM",
                    titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);

            document.add(title);

            document.add(new Paragraph(" "));

            // ======================================
            // Report Title
            // ======================================

            com.itextpdf.text.Font headingFont =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            14,
                            com.itextpdf.text.Font.BOLD
                    );

            Paragraph heading = new Paragraph(
                    "EMPLOYEE REPORT",
                    headingFont
            );

            heading.setAlignment(Element.ALIGN_CENTER);

            document.add(heading);

            document.add(new Paragraph(" "));

            // ======================================
            // Report Information
            // ======================================

            document.add(
                    new Paragraph(
                            "Report Type : " + reportType
                    )
            );

            document.add(
                    new Paragraph(
                            "Generated On : " + new java.util.Date()
                    )
            );

            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);

            table.setWidthPercentage(100);

            table.setSpacingBefore(10);

            table.setSpacingAfter(10);

            table.setWidths(new float[]{
                    1.2f,
                    3.0f,
                    2.5f,
                    2.5f,
                    2.5f,
                    2.0f
            });

            table.addCell("ID");
            table.addCell("Employee");
            table.addCell("Department");
            table.addCell("Designation");
            table.addCell("Phone");
            table.addCell("Status");

            for (Employee employee : employeeList) {

                table.addCell(String.valueOf(employee.getEmployeeId()));

                table.addCell(employee.getEmployeeName());

                table.addCell(employee.getDepartment());

                table.addCell(employee.getDesignation());

                table.addCell(employee.getPhone());

                table.addCell(employee.getEmploymentStatus());

            }

            document.add(table);

            document.add(new Paragraph(" "));

            document.add(
                    new Paragraph(
                            "Total Employees : " + employeeList.size()
                    )
            );

            document.close();

            showModernMessageDialog(
                    this,
                    "Employee Report generated successfully!\n\n"
                            + "Saved at:\n"
                            + pdfFile.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            e.printStackTrace();

            showModernMessageDialog(
                    this,
                    "Failed to generate employee report!",
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

}