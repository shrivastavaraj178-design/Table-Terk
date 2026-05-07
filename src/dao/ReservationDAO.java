package dao;

import model.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationDAO - Handles all database operations for reservations
 */
public class ReservationDAO {

    private Connection conn;

    public ReservationDAO() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Create a new reservation
     * @return generated ID, or -1 on failure
     */
    public int createReservation(Reservation reservation) {
        String sql = "INSERT INTO reservations (user_id, table_id, reservation_date, reservation_time, " +
                     "party_size, status, special_requests) VALUES (?, ?, ?, ?, ?, 'confirmed', ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1,    reservation.getUserId());
            stmt.setInt(2,    reservation.getTableId());
            stmt.setDate(3,   reservation.getReservationDate());
            stmt.setTime(4,   reservation.getReservationTime());
            stmt.setInt(5,    reservation.getPartySize());
            stmt.setString(6, reservation.getSpecialRequests());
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
     * Get all reservations for a specific user
     */
    public List<Reservation> getReservationsByUser(int userId) {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT r.*, t.table_number FROM reservations r " +
                     "JOIN restaurant_tables t ON r.table_id = t.id " +
                     "WHERE r.user_id = ? ORDER BY r.reservation_date DESC, r.reservation_time DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRowToReservation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get all reservations (admin view)
     */
    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT r.*, t.table_number, u.name AS user_name FROM reservations r " +
                     "JOIN restaurant_tables t ON r.table_id = t.id " +
                     "JOIN users u ON r.user_id = u.id " +
                     "ORDER BY r.reservation_date DESC, r.reservation_time DESC";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Reservation res = mapRowToReservation(rs);
                try { res.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
                list.add(res);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Cancel a reservation by ID
     */
    public boolean cancelReservation(int reservationId) {
        String sql = "UPDATE reservations SET status = 'cancelled' WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Check if a table is already reserved at a given date/time
     */
    public boolean isTableBooked(int tableId, Date date, Time time) {
        String sql = "SELECT id FROM reservations WHERE table_id = ? AND reservation_date = ? " +
                     "AND reservation_time = ? AND status != 'cancelled'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tableId);
            stmt.setDate(2, date);
            stmt.setTime(3, time);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count total reservations (for admin stats)
     */
    public int getTotalReservations() {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status != 'cancelled'";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Helper: map a ResultSet row to a Reservation object
    private Reservation mapRowToReservation(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setTableId(rs.getInt("table_id"));
        r.setReservationDate(rs.getDate("reservation_date"));
        r.setReservationTime(rs.getTime("reservation_time"));
        r.setPartySize(rs.getInt("party_size"));
        r.setStatus(rs.getString("status"));
        r.setSpecialRequests(rs.getString("special_requests"));
        try { r.setTableNumber(rs.getInt("table_number")); } catch (SQLException ignored) {}
        return r;
    }
}
