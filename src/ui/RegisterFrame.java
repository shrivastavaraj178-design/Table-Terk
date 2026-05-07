package ui;

import service.AuthService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * RegisterFrame - New user registration screen
 */
public class RegisterFrame extends JFrame {

    private JTextField     nameField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField     phoneField;
    private AuthService    authService;

    public RegisterFrame() {
        authService = new AuthService();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - Register");
        setSize(470, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 25, 35));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 25, 35));
        headerPanel.setBorder(new EmptyBorder(30, 30, 10, 30));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("🍽 TableTrek");
        logo.setFont(new Font("Serif", Font.BOLD, 28));
        logo.setForeground(new Color(255, 180, 50));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Create Your Account");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(160, 160, 180));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logo);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(subtitle);

        // Form
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(35, 35, 50));
        formPanel.setBorder(new CompoundBorder(
            new EmptyBorder(0, 30, 20, 30),
            new CompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
                new EmptyBorder(25, 30, 25, 30)
            )
        ));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Sign Up");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(20));

        // Name
        formPanel.add(makeLabel("Full Name"));
        formPanel.add(Box.createVerticalStrut(4));
        nameField = makeTextField("e.g. Rahul Sharma");
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(12));

        // Email
        formPanel.add(makeLabel("Email Address"));
        formPanel.add(Box.createVerticalStrut(4));
        emailField = makeTextField("e.g. rahul@email.com");
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(12));

        // Phone
        formPanel.add(makeLabel("Phone Number"));
        formPanel.add(Box.createVerticalStrut(4));
        phoneField = makeTextField("10-digit number");
        formPanel.add(phoneField);
        formPanel.add(Box.createVerticalStrut(12));

        // Password
        formPanel.add(makeLabel("Password (min 6 chars)"));
        formPanel.add(Box.createVerticalStrut(4));
        passwordField = makePasswordField();
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(12));

        // Confirm Password
        formPanel.add(makeLabel("Confirm Password"));
        formPanel.add(Box.createVerticalStrut(4));
        confirmField = makePasswordField();
        formPanel.add(confirmField);
        formPanel.add(Box.createVerticalStrut(22));

        // Register button
        JButton registerBtn = makeButton("Create Account", new Color(255, 140, 0));
        registerBtn.addActionListener(e -> handleRegister());
        formPanel.add(registerBtn);
        formPanel.add(Box.createVerticalStrut(12));

        // Back to login link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        linkPanel.setBackground(new Color(35, 35, 50));
        JLabel hasAccount = new JLabel("Already have an account? ");
        hasAccount.setForeground(new Color(160, 160, 180));
        hasAccount.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel loginLink = new JLabel("Login here");
        loginLink.setForeground(new Color(255, 180, 50));
        loginLink.setFont(new Font("SansSerif", Font.BOLD, 13));
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginFrame();
            }
        });
        linkPanel.add(hasAccount);
        linkPanel.add(loginLink);
        formPanel.add(linkPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private void handleRegister() {
        String name            = nameField.getText().trim();
        String email           = emailField.getText().trim();
        String phone           = phoneField.getText().trim();
        String password        = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmField.getPassword()).trim();

        // Clear placeholder values
        if (name.equals("e.g. Rahul Sharma")) name = "";
        if (email.equals("e.g. rahul@email.com")) email = "";
        if (phone.equals("10-digit number")) phone = "";

        String result = authService.register(name, email, password, confirmPassword, phone);

        if (result.equals("success")) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully!\nYou can now login.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginFrame();
        } else {
            JOptionPane.showMessageDialog(this, result, "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─── UI Helpers ───────────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(160, 160, 180));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setBackground(new Color(45, 45, 65));
        tf.setForeground(new Color(100, 100, 120));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(new Color(200, 200, 220));
                }
            }
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(new Color(100, 100, 120));
                }
            }
        });
        return tf;
    }

    private JPasswordField makePasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pf.setBackground(new Color(45, 45, 65));
        pf.setForeground(new Color(200, 200, 220));
        pf.setCaretColor(Color.WHITE);
        pf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        pf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return pf;
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }
}
