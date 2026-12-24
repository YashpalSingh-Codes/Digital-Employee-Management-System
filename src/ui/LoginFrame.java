package ui;

import database.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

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

    private static final Font FONT_HEADER = new Font("Segoe UI Semibold", Font.PLAIN, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI Bold", Font.PLAIN, 15);
    private static final Font FONT_LABEL = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI Semibold", Font.PLAIN, 13);

    //==========================================
    // Components
    //==========================================

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnClear;

    //==========================================
    // Constructor
    //==========================================

    public LoginFrame() {

        setTitle("Digital Employee Management System");
        setSize(520, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Modern Card Container
        ModernCardPanel cardPanel = new ModernCardPanel(new BorderLayout(0, 20));
        cardPanel.setBackground(COLOR_CARD_BG);
        cardPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Section
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Digital Employee Management System", SwingConstants.CENTER);
        lblTitle.setFont(FONT_HEADER);
        lblTitle.setForeground(COLOR_PRIMARY);

        JLabel lblLogin = new JLabel("HR LOGIN", SwingConstants.CENTER);
        lblLogin.setFont(FONT_SUBTITLE);
        lblLogin.setForeground(COLOR_TEXT_MUTED);

        headerPanel.add(lblTitle);
        headerPanel.add(lblLogin);

        cardPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(FONT_LABEL);
        lblUser.setForeground(COLOR_TEXT_MUTED);

        txtUsername = createStyledTextField();

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(FONT_LABEL);
        lblPass.setForeground(COLOR_TEXT_MUTED);

        txtPassword = createStyledPasswordField();

        // Row 0: Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(lblUser, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        formPanel.add(txtUsername, gbc);

        // Row 1: Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(lblPass, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        formPanel.add(txtPassword, gbc);

        cardPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons Bar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        btnLogin = createStyledButton("Login", COLOR_ACCENT_BLUE, Color.WHITE);
        btnClear = createStyledButton("Clear", new Color(226, 232, 240), COLOR_TEXT_DARK);

        btnLogin.setPreferredSize(new Dimension(110, 36));
        btnClear.setPreferredSize(new Dimension(110, 36));

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnClear);

        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // Event Listeners
        btnLogin.addActionListener(this::login);

        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
        });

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

        JLabel lblMessage = new JLabel("<html><body style='width: 240px;'>" + message.replace("\n", "<br>") + "</body></html>");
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

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(FONT_INPUT);
        textField.setPreferredSize(new Dimension(0, 36));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)
        ));
        return textField;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(FONT_INPUT);
        passwordField.setPreferredSize(new Dimension(0, 36));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)
        ));
        return passwordField;
    }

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
    // Action Handlers & Logic
    //==========================================

    private void login(ActionEvent e) {

        String username = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword());

        if(username.isEmpty() || password.isEmpty()) {

            showModernMessageDialog(
                    this,
                    "Please enter Username and Password.",
                    "Input Required",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        try {

            String query =
                    "SELECT * FROM hr_login WHERE username=? AND password=?";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement ps = connection.prepareStatement(query)) {

                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        showModernMessageDialog(
                                this,
                                "Login Successful!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dispose();

                        new DashboardFrame();
                        txtPassword.setText("");

                    } else {

                        showModernMessageDialog(
                                this,
                                "Invalid Username or Password!",
                                "Authentication Failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                        txtPassword.setText("");

                    }

                }

            }

        }

        catch(Exception ex) {

            ex.printStackTrace();

            showModernMessageDialog(
                    this,
                    "Database Error!",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

}