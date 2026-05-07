package ui;

import dao.TableDAO;
import model.Table;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * TableViewFrame - Shows all restaurant tables with their status
 */
public class TableViewFrame extends JFrame {

    private User     user;
    private TableDAO tableDAO;

    public TableViewFrame(User user) {
        this.user     = user;
        this.tableDAO = new TableDAO();
        setupUI();
    }

    private void setupUI() {
        setTitle("TableTrek - All Tables");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(25, 25, 35));

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 35, 50));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("🪑  Restaurant Tables");
        title.setFont(new Font("Serif", Font.BOLD, 22));
        title.setForeground(new Color(255, 180, 50));

        JButton refreshBtn = makeButton("🔄 Refresh", new Color(60, 60, 80));
        refreshBtn.addActionListener(e -> { dispose(); new TableViewFrame(user); });

        JButton backBtn = makeButton("← Back", new Color(80, 80, 100));
        backBtn.addActionListener(e -> { dispose(); new Dashboard(user); });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(new Color(35, 35, 50));
        btnPanel.add(refreshBtn);
        btnPanel.add(backBtn);

        header.add(title, BorderLayout.WEST);
        header.add(btnPanel, BorderLayout.EAST);

        // ── Legend ──
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        legend.setBackground(new Color(25, 25, 35));
        legend.add(makeLegend("●", "Available",  new Color(50, 200, 100)));
        legend.add(makeLegend("●", "Reserved",   new Color(230, 180, 50)));
        legend.add(makeLegend("●", "Occupied",   new Color(220, 80, 80)));

        // ── Table ──
        String[] columns = { "Table #", "Capacity", "Location", "Status" };
        List<Table> tables = tableDAO.getAllTables();
        Object[][] data = new Object[tables.size()][4];

        for (int i = 0; i < tables.size(); i++) {
            Table t = tables.get(i);
            data[i][0] = "Table " + t.getTableNumber();
            data[i][1] = t.getCapacity() + " seats";
            data[i][2] = t.getLocation();
            data[i][3] = t.getStatus().substring(0, 1).toUpperCase() + t.getStatus().substring(1);
        }

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setBackground(new Color(35, 35, 50));
        table.setForeground(new Color(200, 200, 220));
        table.setGridColor(new Color(50, 50, 70));
        table.setRowHeight(36);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(60, 80, 120));
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(new Color(45, 45, 65));
        tableHeader.setForeground(new Color(255, 180, 50));
        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 13));

        // Color status column
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = val.toString().toLowerCase();
                if (status.equals("available")) {
                    setForeground(new Color(50, 200, 100));
                } else if (status.equals("reserved")) {
                    setForeground(new Color(230, 180, 50));
                } else {
                    setForeground(new Color(220, 80, 80));
                }
                setBackground(sel ? new Color(60, 80, 120) : new Color(35, 35, 50));
                setHorizontalAlignment(CENTER);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                return this;
            }
        });

        // Center all columns
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        center.setBackground(new Color(35, 35, 50));
        center.setForeground(new Color(200, 200, 220));
        for (int i = 0; i < 3; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(35, 35, 50));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        scrollPane.setBorder(new EmptyBorder(0, 20, 20, 20));

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(legend, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        // Adjust layout
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(header, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(25, 25, 35));
        centerPanel.add(legend, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JLabel makeLegend(String symbol, String text, Color color) {
        JLabel lbl = new JLabel(symbol + " " + text);
        lbl.setForeground(color);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(new Color(200, 200, 220));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
