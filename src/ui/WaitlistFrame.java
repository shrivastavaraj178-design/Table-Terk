package ui;

import dao.WaitlistDAO;
import model.User;
import model.Waitlist;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * WaitlistFrame - Join and view the waitlist
 */
public class WaitlistFrame extends JFrame {

    private User        user;
    private WaitlistDAO waitlistDAO;

    // Form fields
    private JSpinner   partySizeSpinner;
    private JTextField dateField;
    private JComboBox<String> timeCombo;

    public WaitlistFrame(User user) {
        this.user        = user;
        this.waitlistDAO = new WaitlistDAO();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - Waitlist");
        setSize(700, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 25, 35));

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 35, 50));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("⏳  Waitlist");
        title.setFont(new Font("Serif", Font.BOLD, 22));
        title.setForeground(new Color(255, 180, 50));

        JButton backBtn = makeButton("← Back", new Color(80, 80, 100));
        backBtn.addActionListener(e -> { dispose(); new Dashboard(user); });

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // ── Split: Form (left) + My Entries (right) ──
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildJoinPanel(), buildMyWaitlistPanel());
        splitPane.setDividerLocation(320);
        splitPane.setDividerSize(4);
        splitPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        splitPane.setBackground(new Color(25, 25, 35));

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // ─── Join Waitlist Form ───────────────────────────────────────────────────
    private JPanel buildJoinPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(new Color(25, 25, 35));

        JPanel card = new JPanel();
        card.setBackground(new Color(35, 35, 50));
        card.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("Join Waitlist");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(Color.WHITE);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createVerticalStrut(5));

        JLabel info = new JLabel("<html><font color='#9090a0' size='2'>No tables available? Add yourself<br>to the waitlist and we'll notify you.</font></html>");
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(info);
        card.add(Box.createVerticalStrut(20));

        // Party Size
        card.add(makeLabel("Party Size"));
        card.add(Box.createVerticalStrut(5));
        partySizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        styleSpinner(partySizeSpinner);
        partySizeSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(partySizeSpinner);
        card.add(Box.createVerticalStrut(12));

        // Preferred Date
        card.add(makeLabel("Preferred Date (YYYY-MM-DD)"));
        card.add(Box.createVerticalStrut(5));
        dateField = new JTextField(getTodayString());
        styleTextField(dateField);
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(dateField);
        card.add(Box.createVerticalStrut(12));

        // Preferred Time
        card.add(makeLabel("Preferred Time"));
        card.add(Box.createVerticalStrut(5));
        String[] times = { "12:00", "12:30", "13:00", "13:30", "14:00",
                            "18:00", "18:30", "19:00", "19:30", "20:00", "20:30", "21:00" };
        timeCombo = new JComboBox<>(times);
        styleCombo(timeCombo);
        timeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(timeCombo);
        card.add(Box.createVerticalStrut(25));

        // Submit button
        JButton joinBtn = makeButton("➕  Join Waitlist", new Color(200, 120, 50));
        joinBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        joinBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        joinBtn.addActionListener(e -> handleJoinWaitlist());
        card.add(joinBtn);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private void handleJoinWaitlist() {
        String dateStr = dateField.getText().trim();
        String timeStr = (String) timeCombo.getSelectedItem();
        int    party   = (int) partySizeSpinner.getValue();

        Date date;
        try {
            date = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            showError("Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        Time time;
        try {
            time = Time.valueOf(timeStr + ":00");
        } catch (IllegalArgumentException e) {
            showError("Invalid time.");
            return;
        }

        Waitlist entry = new Waitlist(user.getId(), party, date, time);
        int id = waitlistDAO.addToWaitlist(entry);

        if (id > 0) {
            JOptionPane.showMessageDialog(this,
                "✅ You've been added to the waitlist!\nWe'll notify you when a table opens up.",
                "Waitlist Joined", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new WaitlistFrame(user);
        } else {
            showError("Could not join waitlist. Please try again.");
        }
    }

    // ─── My Waitlist Entries ──────────────────────────────────────────────────
    private JPanel buildMyWaitlistPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 25, 35));

        JLabel sectionTitle = new JLabel("  My Waitlist Entries");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        sectionTitle.setForeground(new Color(200, 200, 220));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        List<Waitlist> entries = waitlistDAO.getWaitlistByUser(user.getId());

        String[] cols = { "Date", "Time", "Party", "Status", "Leave" };
        Object[][] data = new Object[entries.size()][5];

        for (int i = 0; i < entries.size(); i++) {
            Waitlist w = entries.get(i);
            data[i][0] = w.getPreferredDate();
            data[i][1] = w.getPreferredTime();
            data[i][2] = w.getPartySize() + " people";
            data[i][3] = "Waiting";
            data[i][4] = "Leave";
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return c == 4; }
        };

        JTable table = new JTable(model);
        styleTable(table);

        // Leave button
        table.getColumn("Leave").setCellRenderer(new LeaveButtonRenderer());
        table.getColumn("Leave").setCellEditor(new LeaveButtonEditor(new JCheckBox(), entries, table));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(35, 35, 50));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));

        panel.add(sectionTitle, BorderLayout.NORTH);
        if (entries.isEmpty()) {
            JLabel empty = new JLabel("You're not on the waitlist.", SwingConstants.CENTER);
            empty.setForeground(new Color(140, 140, 160));
            empty.setFont(new Font("SansSerif", Font.ITALIC, 13));
            panel.add(empty, BorderLayout.CENTER);
        } else {
            panel.add(scroll, BorderLayout.CENTER);
        }

        return panel;
    }

    // ─── Leave Button Renderer/Editor ─────────────────────────────────────────
    class LeaveButtonRenderer extends JButton implements TableCellRenderer {
        public LeaveButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(180, 60, 60));
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setBorderPainted(false);
        }
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            setText(val == null ? "" : val.toString());
            return this;
        }
    }

    class LeaveButtonEditor extends DefaultCellEditor {
        private JButton btn;
        private List<Waitlist> entries;
        private int currentRow;

        public LeaveButtonEditor(JCheckBox cb, List<Waitlist> entries, JTable table) {
            super(cb);
            this.entries = entries;
            btn = new JButton("Leave");
            btn.setBackground(new Color(180, 60, 60));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                Waitlist w = entries.get(currentRow);
                int confirm = JOptionPane.showConfirmDialog(WaitlistFrame.this,
                    "Remove yourself from the waitlist?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean ok = waitlistDAO.removeFromWaitlist(w.getId());
                    if (ok) {
                        dispose();
                        new WaitlistFrame(user);
                    }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable t, Object val,
                boolean sel, int row, int col) {
            currentRow = row;
            return btn;
        }
        public Object getCellEditorValue() { return "Leave"; }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private void styleTable(JTable table) {
        table.setBackground(new Color(35, 35, 50));
        table.setForeground(new Color(200, 200, 220));
        table.setGridColor(new Color(50, 50, 70));
        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(60, 80, 120));
        table.setFillsViewportHeight(true);
        JTableHeader h = table.getTableHeader();
        h.setBackground(new Color(45, 45, 65));
        h.setForeground(new Color(255, 180, 50));
        h.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(160, 160, 180));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void styleTextField(JTextField tf) {
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tf.setBackground(new Color(45, 45, 65));
        tf.setForeground(new Color(200, 200, 220));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            new EmptyBorder(4, 8, 4, 8)
        ));
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setBackground(new Color(45, 45, 65));
        combo.setForeground(new Color(200, 200, 220));
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setBackground(new Color(45, 45, 65));
        editor.getTextField().setForeground(new Color(200, 200, 220));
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
        return java.time.LocalDate.now().toString();
    }
}
