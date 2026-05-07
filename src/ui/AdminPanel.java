package ui;

import dao.UserDAO;
import model.Reservation;
import model.Table;
import model.Waitlist;
import service.AuthService;
import service.ReservationService;
import service.TableService;
import dao.WaitlistDAO;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * AdminPanel - Full control panel for admin users
 * Tabs: Dashboard | All Reservations | Manage Tables | Waitlist
 */
public class AdminPanel extends JFrame {

    private ReservationService reservationService;
    private TableService       tableService;
    private WaitlistDAO        waitlistDAO;
    private UserDAO            userDAO;

    public AdminPanel() {
        this.reservationService = new ReservationService();
        this.tableService       = new TableService();
        this.waitlistDAO        = new WaitlistDAO();
        this.userDAO            = new UserDAO();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - Admin Panel");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(20, 20, 30));

        // ── Top Bar ──
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 30, 45));
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel logo = new JLabel("🍽  TableTrek  ·  Admin Panel");
        logo.setFont(new Font("Serif", Font.BOLD, 22));
        logo.setForeground(new Color(255, 180, 50));

        JButton logoutBtn = makeButton("Logout", new Color(160, 40, 40));
        logoutBtn.addActionListener(e -> {
            AuthService.logout();
            dispose();
            new LoginFrame();
        });

        topBar.add(logo, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // ── Tabs ──
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(30, 30, 45));
        tabs.setForeground(new Color(200, 200, 220));
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab("📊 Overview",        buildOverviewTab());
        tabs.addTab("📋 Reservations",    buildReservationsTab());
        tabs.addTab("🪑 Manage Tables",   buildTablesTab());
        tabs.addTab("⏳ Waitlist",         buildWaitlistTab());

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // ─── TAB 1: Overview ──────────────────────────────────────────────────────
    private JPanel buildOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(20, 20, 30));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        statsRow.setBackground(new Color(20, 20, 30));

        int totalCustomers    = userDAO.getTotalCustomers();
        int totalReservations = reservationService.getTotalReservations();
        int availableTables   = tableService.countAvailableTables();
        int waitlistCount     = waitlistDAO.getWaitlistCount();

        statsRow.add(makeStatCard("👥", String.valueOf(totalCustomers),    "Total Customers",   new Color(80, 140, 220)));
        statsRow.add(makeStatCard("📋", String.valueOf(totalReservations), "Active Bookings",   new Color(50, 180, 100)));
        statsRow.add(makeStatCard("🪑", String.valueOf(availableTables),   "Available Tables",  new Color(200, 150, 50)));
        statsRow.add(makeStatCard("⏳", String.valueOf(waitlistCount),      "On Waitlist",       new Color(180, 80, 180)));

        // Quick info
        JPanel infoCard = new JPanel();
        infoCard.setBackground(new Color(30, 30, 45));
        infoCard.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));

        JLabel infoTitle = new JLabel("Quick Actions");
        infoTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        infoTitle.setForeground(Color.WHITE);
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint1 = new JLabel("→  Use 'Reservations' tab to view & cancel any booking.");
        JLabel hint2 = new JLabel("→  Use 'Manage Tables' tab to add or remove tables.");
        JLabel hint3 = new JLabel("→  Use 'Waitlist' tab to see who is waiting.");

        for (JLabel lbl : new JLabel[]{hint1, hint2, hint3}) {
            lbl.setForeground(new Color(160, 160, 180));
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        infoCard.add(infoTitle);
        infoCard.add(Box.createVerticalStrut(15));
        infoCard.add(hint1);
        infoCard.add(Box.createVerticalStrut(8));
        infoCard.add(hint2);
        infoCard.add(Box.createVerticalStrut(8));
        infoCard.add(hint3);

        panel.add(statsRow, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(20), BorderLayout.CENTER);
        panel.add(infoCard, BorderLayout.SOUTH);

        return panel;
    }

    // ─── TAB 2: All Reservations ──────────────────────────────────────────────
    private JPanel buildReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(20, 20, 30));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        List<Reservation> reservations = reservationService.getAllReservations();

        String[] cols = { "ID", "Customer", "Table", "Date", "Time", "Party", "Status", "Cancel" };
        Object[][] data = new Object[reservations.size()][8];

        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            data[i][0] = r.getId();
            data[i][1] = r.getUserName() != null ? r.getUserName() : "—";
            data[i][2] = "Table " + r.getTableNumber();
            data[i][3] = r.getReservationDate();
            data[i][4] = r.getReservationTime();
            data[i][5] = r.getPartySize();
            data[i][6] = r.getStatus();
            data[i][7] = "Cancel";
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };

        JTable table = new JTable(model);
        styleTable(table);

        // Status color renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = val.toString().toLowerCase();
                setForeground(status.equals("confirmed") ? new Color(50, 200, 100) :
                              status.equals("cancelled") ? new Color(200, 80, 80) :
                              new Color(200, 180, 50));
                setBackground(sel ? new Color(60, 80, 120) : new Color(35, 35, 50));
                setFont(new Font("SansSerif", Font.BOLD, 12));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        // Cancel button
        table.getColumn("Cancel").setCellRenderer(new AdminBtnRenderer("Cancel", new Color(160, 40, 40)));
        table.getColumn("Cancel").setCellEditor(new AdminBtnEditor(new JCheckBox(), reservations, table));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(35, 35, 50));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── TAB 3: Manage Tables ─────────────────────────────────────────────────
    private JPanel buildTablesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(new Color(20, 20, 30));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Add Table form
        JPanel addCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        addCard.setBackground(new Color(30, 30, 45));
        addCard.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(10, 15, 10, 15)
        ));

        JLabel formTitle = new JLabel("Add New Table:");
        formTitle.setForeground(new Color(255, 180, 50));
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 13));

        JTextField tableNumField = new JTextField(5);
        JTextField capacityField = new JTextField(5);
        JTextField locationField = new JTextField(12);
        styleAdminField(tableNumField, "Table #");
        styleAdminField(capacityField, "Capacity");
        styleAdminField(locationField, "Location");

        JButton addBtn = makeButton("➕ Add", new Color(50, 160, 80));
        addBtn.addActionListener(e -> {
            String result = tableService.addTable(
                tableNumField.getText(), capacityField.getText(), locationField.getText()
            );
            if (result.equals("success")) {
                JOptionPane.showMessageDialog(this, "Table added!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTablesTab(panel);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        addCard.add(formTitle);
        addCard.add(new JLabel("Table #:") {{ setForeground(new Color(160,160,180)); }});
        addCard.add(tableNumField);
        addCard.add(new JLabel("Capacity:") {{ setForeground(new Color(160,160,180)); }});
        addCard.add(capacityField);
        addCard.add(new JLabel("Location:") {{ setForeground(new Color(160,160,180)); }});
        addCard.add(locationField);
        addCard.add(addBtn);

        // Tables table
        List<Table> tables = tableService.getAllTables();
        String[] cols = { "ID", "Table #", "Capacity", "Location", "Status", "Delete" };
        Object[][] data = new Object[tables.size()][6];

        for (int i = 0; i < tables.size(); i++) {
            Table t = tables.get(i);
            data[i][0] = t.getId();
            data[i][1] = t.getTableNumber();
            data[i][2] = t.getCapacity();
            data[i][3] = t.getLocation();
            data[i][4] = t.getStatus();
            data[i][5] = "Delete";
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        table.getColumn("Delete").setCellRenderer(new AdminBtnRenderer("Delete", new Color(160, 40, 40)));
        table.getColumn("Delete").setCellEditor(new TableDeleteEditor(new JCheckBox(), tables, panel));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(35, 35, 50));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));

        panel.add(addCard, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshTablesTab(JPanel panel) {
        // Rebuild the tables tab by removing all and re-adding
        Container parent = panel.getParent();
        int index = -1;
        JTabbedPane tabs = null;
        if (parent instanceof JTabbedPane) {
            tabs = (JTabbedPane) parent;
            for (int i = 0; i < tabs.getTabCount(); i++) {
                if (tabs.getComponentAt(i) == panel) { index = i; break; }
            }
            if (index >= 0) {
                tabs.setComponentAt(index, buildTablesTab());
            }
        }
    }

    // ─── TAB 4: Waitlist ──────────────────────────────────────────────────────
    private JPanel buildWaitlistTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(20, 20, 30));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        List<Waitlist> waitlist = waitlistDAO.getAllWaitlist();

        String[] cols = { "ID", "Customer", "Party", "Preferred Date", "Preferred Time", "Added At" };
        Object[][] data = new Object[waitlist.size()][6];

        for (int i = 0; i < waitlist.size(); i++) {
            Waitlist w = waitlist.get(i);
            data[i][0] = w.getId();
            data[i][1] = w.getUserName() != null ? w.getUserName() : "—";
            data[i][2] = w.getPartySize() + " people";
            data[i][3] = w.getPreferredDate();
            data[i][4] = w.getPreferredTime();
            data[i][5] = w.getAddedAt();
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(35, 35, 50));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));

        if (waitlist.isEmpty()) {
            JLabel empty = new JLabel("Waitlist is empty.", SwingConstants.CENTER);
            empty.setForeground(new Color(140, 140, 160));
            empty.setFont(new Font("SansSerif", Font.ITALIC, 14));
            panel.add(empty, BorderLayout.CENTER);
        } else {
            panel.add(scroll, BorderLayout.CENTER);
        }

        return panel;
    }

    // ─── Button Renderers / Editors ───────────────────────────────────────────

    class AdminBtnRenderer extends JButton implements TableCellRenderer {
        public AdminBtnRenderer(String text, Color bg) {
            setOpaque(true); setText(text);
            setBackground(bg); setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setBorderPainted(false);
        }
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            return this;
        }
    }

    class AdminBtnEditor extends DefaultCellEditor {
        private JButton btn;
        private List<Reservation> reservations;
        private int currentRow;

        public AdminBtnEditor(JCheckBox cb, List<Reservation> reservations, JTable table) {
            super(cb);
            this.reservations = reservations;
            btn = new JButton("Cancel");
            btn.setBackground(new Color(160, 40, 40));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.BOLD, 12));
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                Reservation r = reservations.get(currentRow);
                if (r.getStatus().equals("cancelled")) {
                    JOptionPane.showMessageDialog(AdminPanel.this,
                        "Already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(AdminPanel.this,
                    "Cancel reservation #" + r.getId() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean ok = reservationService.cancelReservation(r.getId(), r.getTableId());
                    if (ok) {
                        JOptionPane.showMessageDialog(AdminPanel.this,
                            "Reservation cancelled.", "Done", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new AdminPanel();
                    }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable t, Object val,
                boolean sel, int row, int col) {
            currentRow = row; return btn;
        }
        public Object getCellEditorValue() { return "Cancel"; }
    }

    class TableDeleteEditor extends DefaultCellEditor {
        private JButton btn;
        private List<Table> tables;
        private int currentRow;

        public TableDeleteEditor(JCheckBox cb, List<Table> tables, JPanel parentPanel) {
            super(cb);
            this.tables = tables;
            btn = new JButton("Delete");
            btn.setBackground(new Color(160, 40, 40));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.BOLD, 12));
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                Table t = tables.get(currentRow);
                int confirm = JOptionPane.showConfirmDialog(AdminPanel.this,
                    "Delete Table #" + t.getTableNumber() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean ok = tableService.deleteTable(t.getId());
                    if (ok) {
                        JOptionPane.showMessageDialog(AdminPanel.this,
                            "Table deleted.", "Done", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new AdminPanel();
                    } else {
                        JOptionPane.showMessageDialog(AdminPanel.this,
                            "Cannot delete — table may have reservations.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable t, Object val,
                boolean sel, int row, int col) {
            currentRow = row; return btn;
        }
        public Object getCellEditorValue() { return "Delete"; }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private JPanel makeStatCard(String icon, String value, String label, Color color) {
        JPanel card = new JPanel();
        card.setBackground(new Color(30, 30, 45));
        card.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(color, 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 28));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 30));
        valueLbl.setForeground(color);
        valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        nameLbl.setForeground(new Color(140, 140, 160));
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(valueLbl);
        card.add(Box.createVerticalStrut(3));
        card.add(nameLbl);
        return card;
    }

    private void styleTable(JTable table) {
        table.setBackground(new Color(35, 35, 50));
        table.setForeground(new Color(200, 200, 220));
        table.setGridColor(new Color(50, 50, 70));
        table.setRowHeight(36);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(60, 80, 120));
        table.setFillsViewportHeight(true);
        JTableHeader h = table.getTableHeader();
        h.setBackground(new Color(45, 45, 65));
        h.setForeground(new Color(255, 180, 50));
        h.setFont(new Font("SansSerif", Font.BOLD, 13));
    }

    private void styleAdminField(JTextField tf, String placeholder) {
        tf.setText(placeholder);
        tf.setForeground(new Color(100, 100, 120));
        tf.setBackground(new Color(45, 45, 65));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(4, 8, 4, 8)
        ));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (tf.getText().equals(placeholder)) { tf.setText(""); tf.setForeground(new Color(200, 200, 220)); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (tf.getText().isEmpty()) { tf.setText(placeholder); tf.setForeground(new Color(100, 100, 120)); }
            }
        });
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
