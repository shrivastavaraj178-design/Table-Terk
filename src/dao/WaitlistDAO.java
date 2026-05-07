package dao;

import model.Waitlist;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * WaitlistDAO - Handles all database operations for the waitlist
 */
public class WaitlistDAO {

    private Connection conn;

    public WaitlistDAO() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Add a user to the waitlist
     * @return generated ID, or -1 on failure
     */
    public int addToWaitlist(Waitlist entry) {
        String sql = "INSERT INTO waitlist (user_id, party_size, preferred_date, preferred_time) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, entry.getUserId());
            stmt.setInt(2, entry.getPartySize());
            stmt.setDate(3, entry.getPreferredDate());
            stmt.setTime(4, entry.getPreferredTime());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Get all active waitlist entries for a user
     */
    public List<Waitlist> getWaitlistByUser(int userId) {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT * FROM waitlist WHERE user_id = ? AND status = 'waiting' ORDER BY added_at";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRowToWaitlist(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get all waitlist entries (admin view)
     */
    public List<Waitlist> getAllWaitlist() {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT w.*, u.name AS user_name FROM waitlist w " +
                     "JOIN users u ON w.user_id = u.id " +
                     "WHERE w.status = 'waiting' ORDER BY w.added_at";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Waitlist w = mapRowToWaitlist(rs);
                try { w.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
                list.add(w);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Remove (leave) from waitlist
     */
    public boolean removeFromWaitlist(int waitlistId) {
        String sql = "UPDATE waitlist SET status = 'removed' WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, waitlistId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count people currently waiting
     */
    public int getWaitlistCount() {
        String sql = "SELECT COUNT(*) FROM waitlist WHERE status = 'waiting'";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Helper: map a ResultSet row to a Waitlist object
    private Waitlist mapRowToWaitlist(ResultSet rs) throws SQLException {
        Waitlist w = new Waitlist();
        w.setId(rs.getInt("id"));
        w.setUserId(rs.getInt("user_id"));
        w.setPartySize(rs.getInt("party_size"));
        w.setPreferredDate(rs.getDate("preferred_date"));
        w.setPreferredTime(rs.getTime("preferred_time"));
        w.setStatus(rs.getString("status"));
        w.setAddedAt(rs.getTimestamp("added_at"));
        return w;
    }
}
