package ui;

import model.Reservation;
import model.Table;
import model.User;
import service.ReservationService;
import service.TableService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * ReservationFrame - Book a table OR view existing reservations
 * showMyReservations = true → shows list of reservations
 * showMyReservations = false → shows the booking form
 */
public class ReservationFrame extends JFrame {

    private User               user;
    private ReservationService reservationService;
    private TableService       tableService;
    private boolean            showMyReservations;

    // Form fields
    private JComboBox<String> tableCombo;
    private JTextField        dateField;
    private JComboBox<String> timeCombo;
    private JSpinner          partySizeSpinner;
    private JTextArea         requestsArea;

    // Table data (parallel array to tableCombo)
    private List<Table> availableTables;

    public ReservationFrame(User user) {
        this(user, false);
    }

    public ReservationFrame(User user, boolean showMyReservations) {
        this.user               = user;
        this.showMyReservations = showMyReservations;
        this.reservationService = new ReservationService();
        this.tableService       = new TableService();
        setupUI();
    }

    private void setupUI() {
        setTitle(showMyReservations ? "My Reservations" : "Book a Table");
        setSize(700, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 25, 35));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 35, 50));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel(showMyReservations ? "📋  My Reservations" : "📅  Book a Table");
        title.setFont(new Font("Serif", Font.BOLD, 22));
        title.setForeground(new Color(255, 180, 50));

        JButton backBtn = makeButton("← Back", new Color(80, 80, 100));
        backBtn.addActionListener(e -> { dispose(); new Dashboard(user); });

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        if (showMyReservations) {
            mainPanel.add(buildMyReservationsPanel(), BorderLayout.CENTER);
        } else {
            mainPanel.add(buildBookingFormPanel(), BorderLayout.CENTER);
        }

        add(mainPanel);
        setVisible(true);
    }

    // ─── Booking Form ─────────────────────────────────────────────────────────
    private JPanel buildBookingFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(new Color(25, 25, 35));
        outer.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel formCard = new JPanel();
        formCard.setBackground(new Color(35, 35, 50));
        formCard.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(25, 30, 25, 30)
        ));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 5, 8, 5);
        gbc.anchor  = GridBagConstraints.WEST;
        gbc.fill    = GridBagConstraints.HORIZONTAL;

        // Row 0: Party size (ask first so we can filter tables)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCard.add(makeLabel("Party Size"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        partySizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        styleSpinner(partySizeSpinner);
        formCard.add(partySizeSpinner, gbc);

        // Load tables button
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(makeLabel("Select Table"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        tableCombo = new JComboBox<>();
        styleCombo(tableCombo);
        loadTables(2); // default for 2 people
        formCard.add(tableCombo, gbc);

        JButton findBtn = makeButton("Find Tables for Party", new Color(60, 120, 200));
        findBtn.addActionListener(e -> {
            int size = (int) partySizeSpinner.getValue();
            loadTables(size);
        });
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formCard.add(findBtn, gbc);
        gbc.gridwidth = 1;

        // Date
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formCard.add(makeLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        dateField = new JTextField(getTodayString());
        styleTextField(dateField);
        formCard.add(dateField, gbc);

        // Time
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formCard.add(makeLabel("Time"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        String[] times = { "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
                            "18:00", "18:30", "19:00", "19:30", "20:00", "20:30", "21:00" };
        timeCombo = new JComboBox<>(times);
        styleCombo(timeCombo);
        formCard.add(timeCombo, gbc);

        // Special requests
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formCard.add(makeLabel("Special Requests"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        requestsArea = new JTextArea(3, 20);
        requestsArea.setBackground(new Color(45, 45, 65));
        requestsArea.setForeground(new Color(200, 200, 220));
        requestsArea.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(5, 8, 5, 8)
        ));
        requestsArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        requestsArea.setLineWrap(true);
        formCard.add(new JScrollPane(requestsArea), gbc);

        // Book button
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton bookBtn = makeButton("✅  Confirm Reservation", new Color(50, 160, 90));
        bookBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        bookBtn.addActionListener(e -> handleBooking());
        formCard.add(bookBtn, gbc);

        outer.add(formCard, BorderLayout.CENTER);
        return outer;
    }

    private void handleBooking() {
        if (tableCombo.getItemCount() == 0) {
            showError("No tables available. Please adjust party size or date.");
            return;
        }
        int selectedIndex = tableCombo.getSelectedIndex();
        if (selectedIndex < 0) { showError("Please select a table."); return; }

        Table selectedTable = availableTables.get(selectedIndex);
        String dateStr      = dateField.getText().trim();
        String timeStr      = (String) timeCombo.getSelectedItem();
        int    partySize    = (int) partySizeSpinner.getValue();
        String requests     = requestsArea.getText().trim();

        String result = reservationService.bookTable(
            user.getId(), selectedTable.getId(), dateStr, timeStr, partySize, requests
        );

        if (result.equals("success")) {
            JOptionPane.showMessageDialog(this,
                "🎉 Reservation confirmed!\nTable " + selectedTable.getTableNumber() +
                " on " + dateStr + " at " + timeStr,
                "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new Dashboard(user);
        } else {
            showError(result);
        }
    }

    private void loadTables(int partySize) {
        availableTables = tableService.getAvailableTablesForParty(partySize);
        tableCombo.removeAllItems();
        if (availableTables.isEmpty()) {
            tableCombo.addItem("-- No tables available for " + partySize + " people --");
        } else {
            for (Table t : availableTables) {
                tableCombo.addItem("Table " + t.getTableNumber() +
                    " | Seats " + t.getCapacity() + " | " + t.getLocation());
            }
        }
    }

    // ─── My Reservations ──────────────────────────────────────────────────────
    private JPanel buildMyReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 25, 35));
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));

        List<Reservation> reservations = reservationService.getMyReservations(user.getId());

        String[] cols = { "ID", "Table", "Date", "Time", "Party", "Status", "Action" };
        Object[][] data = new Object[reservations.size()][7];

        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            data[i][0] = r.getId();
            data[i][1] = "Table " + r.getTableNumber();
            data[i][2] = r.getReservationDate();
            data[i][3] = r.getReservationTime();
            data[i][4] = r.getPartySize() + " people";
            data[i][5] = r.getStatus().substring(0, 1).toUpperCase() + r.getStatus().substring(1);
            data[i][6] = "Cancel";
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return c == 6; }
        };

        JTable table = new JTable(model);
        styleTable(table);

        // Cancel button column
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), reservations, table));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(35, 35, 50));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));

        if (reservations.isEmpty()) {
            JLabel empty = new JLabel("You have no reservations yet.", SwingConstants.CENTER);
            empty.setForeground(new Color(140, 140, 160));
            empty.setFont(new Font("SansSerif", Font.ITALIC, 14));
            panel.add(empty, BorderLayout.CENTER);
        } else {
            panel.add(scroll, BorderLayout.CENTER);
        }

        return panel;
    }

    // ─── Button Renderer/Editor for Cancel ────────────────────────────────────
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(180, 60, 60));
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setBorderPainted(false);
        }
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            setText(val == null ? "" : val.toString());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton btn;
        private List<Reservation> reservations;
        private JTable table;
        private int currentRow;

        public ButtonEditor(JCheckBox cb, List<Reservation> reservations, JTable table) {
            super(cb);
            this.reservations = reservations;
            this.table = table;
            btn = new JButton("Cancel");
            btn.setBackground(new Color(180, 60, 60));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.BOLD, 12));
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                Reservation r = reservations.get(currentRow);
                if (r.getStatus().equals("cancelled")) {
                    JOptionPane.showMessageDialog(ReservationFrame.this,
                        "This reservation is already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(ReservationFrame.this,
                    "Cancel reservation for Table " + r.getTableNumber() + " on " + r.getReservationDate() + "?",
                    "Confirm Cancel", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean ok = reservationService.cancelReservation(r.getId(), r.getTableId());
                    if (ok) {
                        JOptionPane.showMessageDialog(ReservationFrame.this,
                            "Reservation cancelled.", "Done", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new ReservationFrame(user, true);
                    }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable t, Object val,
                boolean sel, int row, int col) {
            currentRow = row;
            return btn;
        }
        public Object getCellEditorValue() { return "Cancel"; }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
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

    private void styleTextField(JTextField tf) {
        tf.setBackground(new Color(45, 45, 65));
        tf.setForeground(new Color(200, 200, 220));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(5, 8, 5, 8)
        ));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setBackground(new Color(45, 45, 65));
        combo.setForeground(new Color(200, 200, 220));
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 100), 1));
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.getEditor().getComponent(0).setBackground(new Color(45, 45, 65));
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setForeground(new Color(200, 200, 220));
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setBackground(new Color(45, 45, 65));
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(new Color(160, 160, 180));
        return lbl;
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

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String getTodayString() {
        java.time.LocalDate today = java.time.LocalDate.now();
        return today.toString();
    }
}
