package ui;

import model.User;
import service.AuthService;
import service.ReservationService;
import service.TableService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Dashboard - Main screen for logged-in customers
 */
public class Dashboard extends JFrame {

    private User               user;
    private ReservationService reservationService;
    private TableService       tableService;

    public Dashboard(User user) {
        this.user               = user;
        this.reservationService = new ReservationService();
        this.tableService       = new TableService();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(25, 25, 35));

        // ── TOP BAR ──
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(35, 35, 50));
        topBar.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel welcome = new JLabel("👋  Welcome, " + user.getName() + "!");
        welcome.setFont(new Font("Serif", Font.BOLD, 22));
        welcome.setForeground(new Color(255, 180, 50));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(180, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            AuthService.logout();
            dispose();
            new LoginFrame();
        });

        topBar.add(welcome, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // ── STATS BAR ──
        JPanel statsBar = new JPanel(new GridLayout(1, 3, 10, 0));
        statsBar.setBackground(new Color(25, 25, 35));
        statsBar.setBorder(new EmptyBorder(20, 25, 20, 25));

        int availableTables   = tableService.countAvailableTables();
        int myReservations    = reservationService.getMyReservations(user.getId()).size();

        statsBar.add(makeStatCard("🪑", String.valueOf(availableTables), "Tables Available", new Color(50, 180, 120)));
        statsBar.add(makeStatCard("📋", String.valueOf(myReservations),  "My Reservations",  new Color(80, 130, 220)));
        statsBar.add(makeStatCard("🎫", "Open",                           "Waitlist Status",  new Color(200, 120, 50)));

        // ── MENU GRID ──
        JPanel menuPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        menuPanel.setBackground(new Color(25, 25, 35));
        menuPanel.setBorder(new EmptyBorder(0, 25, 25, 25));

        menuPanel.add(makeMenuCard("🪑", "View Tables",      "See all available tables", new Color(50, 180, 120),  e -> openTableView()));
        menuPanel.add(makeMenuCard("📅", "Book a Table",     "Make a reservation",        new Color(80, 130, 220),  e -> openReservation()));
        menuPanel.add(makeMenuCard("📋", "My Reservations",  "View & manage bookings",    new Color(150, 80, 220),  e -> openMyReservations()));
        menuPanel.add(makeMenuCard("⏳", "Waitlist",         "Join the waitlist",         new Color(200, 120, 50),  e -> openWaitlist()));
        menuPanel.add(makeMenuCard("👤", "My Profile",       "View account details",      new Color(60, 160, 180),  e -> showProfile()));
        menuPanel.add(makeMenuCard("🚪", "Logout",           "Sign out safely",           new Color(180, 60, 60),   e -> { AuthService.logout(); dispose(); new LoginFrame(); }));

        mainPanel.add(topBar,    BorderLayout.NORTH);
        mainPanel.add(statsBar,  BorderLayout.CENTER);
        mainPanel.add(menuPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // ─── Menu Card Button ─────────────────────────────────────────────────────
    private JPanel makeMenuCard(String icon, String title, String desc, Color accent, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(35, 35, 50));
        card.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel inner = new JPanel();
        inner.setBackground(new Color(35, 35, 50));
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLabel.setForeground(new Color(140, 140, 160));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Accent line at top
        JPanel accentLine = new JPanel();
        accentLine.setBackground(accent);
        accentLine.setPreferredSize(new Dimension(0, 3));

        inner.add(iconLabel);
        inner.add(Box.createVerticalStrut(8));
        inner.add(titleLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(descLabel);

        card.add(accentLine, BorderLayout.NORTH);
        card.add(inner, BorderLayout.CENTER);

        // Click handler
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
            public void mouseEntered(MouseEvent e) { card.setBackground(new Color(45, 45, 65)); inner.setBackground(new Color(45, 45, 65)); }
            public void mouseExited(MouseEvent e)  { card.setBackground(new Color(35, 35, 50)); inner.setBackground(new Color(35, 35, 50)); }
        });

        return card;
    }

    // ─── Stat Card ────────────────────────────────────────────────────────────
    private JPanel makeStatCard(String icon, String value, String label, Color color) {
        JPanel card = new JPanel();
        card.setBackground(new Color(35, 35, 50));
        card.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(color, 1),
            new EmptyBorder(12, 16, 12, 16)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));

        JLabel iconLbl  = new JLabel(icon + "  ");
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 26));

        JPanel textPanel = new JPanel();
        textPanel.setBackground(new Color(35, 35, 50));
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLbl.setForeground(color);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        nameLbl.setForeground(new Color(140, 140, 160));

        textPanel.add(valueLbl);
        textPanel.add(nameLbl);
        card.add(iconLbl);
        card.add(textPanel);
        return card;
    }

    // ─── Navigation ───────────────────────────────────────────────────────────
    private void openTableView()       { new TableViewFrame(user); }
    private void openReservation()     { new ReservationFrame(user); }
    private void openMyReservations()  { new ReservationFrame(user, true); }
    private void openWaitlist()        { new WaitlistFrame(user); }

    private void showProfile() {
        String info = "Name:  " + user.getName() + "\n" +
                      "Email: " + user.getEmail() + "\n" +
                      "Phone: " + (user.getPhone() != null ? user.getPhone() : "N/A") + "\n" +
                      "Role:  " + user.getRole();
        JOptionPane.showMessageDialog(this, info, "My Profile", JOptionPane.INFORMATION_MESSAGE);
    }
}
