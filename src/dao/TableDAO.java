package dao;

import model.Table;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TableDAO - Handles all database operations for restaurant tables
 */
public class TableDAO {

    private Connection conn;

    public TableDAO() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Get all tables
     */
    public List<Table> getAllTables() {
        List<Table> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables ORDER BY table_number";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                tables.add(mapRowToTable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    /**
     * Get only available tables with sufficient capacity
     */
    public List<Table> getAvailableTables(int requiredCapacity) {
        List<Table> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE status = 'available' AND capacity >= ? ORDER BY capacity";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requiredCapacity);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tables.add(mapRowToTable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    /**
     * Get table by ID
     */
    public Table getTableById(int id) {
        String sql = "SELECT * FROM restaurant_tables WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRowToTable(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update table status
     */
    public boolean updateTableStatus(int tableId, String status) {
        String sql = "UPDATE restaurant_tables SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, tableId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Add a new table (admin only)
     */
    public boolean addTable(Table table) {
        String sql = "INSERT INTO restaurant_tables (table_number, capacity, location) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, table.getTableNumber());
            stmt.setInt(2, table.getCapacity());
            stmt.setString(3, table.getLocation());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete a table (admin only)
     */
    public boolean deleteTable(int tableId) {
        String sql = "DELETE FROM restaurant_tables WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tableId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count available tables
     */
    public int countAvailableTables() {
        String sql = "SELECT COUNT(*) FROM restaurant_tables WHERE status = 'available'";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Helper: map a ResultSet row to a Table object
    private Table mapRowToTable(ResultSet rs) throws SQLException {
        return new Table(
            rs.getInt("id"),
            rs.getInt("table_number"),
            rs.getInt("capacity"),
            rs.getString("location"),
            rs.getString("status")
        );
    }
}
