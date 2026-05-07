package ui;

import service.AuthService;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame - The first screen the user sees
 */
public class LoginFrame extends JFrame {

    private JTextField     emailField;
    private JPasswordField passwordField;
    private AuthService    authService;

    public LoginFrame() {
        authService = new AuthService();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - Login");
        setSize(450, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient-like background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 25, 35));

        // ── TOP HEADER ──
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 25, 35));
        headerPanel.setBorder(new EmptyBorder(40, 30, 20, 30));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("🍽 TableTrek");
        logo.setFont(new Font("Serif", Font.BOLD, 32));
        logo.setForeground(new Color(255, 180, 50));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Reserve Your Perfect Table");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(160, 160, 180));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logo);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitle);

        // ── FORM PANEL ──
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(35, 35, 50));
        formPanel.setBorder(new CompoundBorder(
            new EmptyBorder(0, 30, 20, 30),
            new CompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
                new EmptyBorder(30, 30, 30, 30)
            )
        ));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel loginLabel = new JLabel("Sign In");
        loginLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        loginLabel.setForeground(Color.WHITE);
        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(loginLabel);
        formPanel.add(Box.createVerticalStrut(25));

        // Email field
        formPanel.add(makeLabel("Email Address"));
        formPanel.add(Box.createVerticalStrut(5));
        emailField = makeTextField("Enter your email");
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(15));

        // Password field
        formPanel.add(makeLabel("Password"));
        formPanel.add(Box.createVerticalStrut(5));
        passwordField = makePasswordField("Enter your password");
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(25));

        // Login button
        JButton loginBtn = makeButton("Login", new Color(255, 140, 0));
        loginBtn.addActionListener(e -> handleLogin());
        formPanel.add(loginBtn);
        formPanel.add(Box.createVerticalStrut(12));

        // Register link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        linkPanel.setBackground(new Color(35, 35, 50));
        JLabel noAccount = new JLabel("Don't have an account? ");
        noAccount.setForeground(new Color(160, 160, 180));
        noAccount.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel registerLink = new JLabel("Register here");
        registerLink.setForeground(new Color(255, 180, 50));
        registerLink.setFont(new Font("SansSerif", Font.BOLD, 13));
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openRegister();
            }
        });
        linkPanel.add(noAccount);
        linkPanel.add(registerLink);
        formPanel.add(linkPanel);

        // Enter key on password → login
        passwordField.addActionListener(e -> handleLogin());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }

        User user = authService.login(email, password);
        if (user != null) {
            dispose();
            if (user.isAdmin()) {
                new AdminPanel();
            } else {
                new Dashboard(user);
            }
        } else {
            showError("Invalid email or password. Please try again.");
            passwordField.setText("");
        }
    }

    private void openRegister() {
        dispose();
        new RegisterFrame();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Error", JOptionPane.ERROR_MESSAGE);
    }

    // ─── UI Helper Methods ─────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(160, 160, 180));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setPreferredSize(new Dimension(300, 40));
        tf.setBackground(new Color(45, 45, 65));
        tf.setForeground(new Color(200, 200, 220));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        // Placeholder behavior
        tf.setForeground(new Color(100, 100, 120));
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

    private JPasswordField makePasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pf.setBackground(new Color(45, 45, 65));
        pf.setForeground(new Color(200, 200, 220));
        pf.setCaretColor(Color.WHITE);
        pf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        pf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return pf;
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }
}
