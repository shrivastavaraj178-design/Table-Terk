package service;

import dao.ReservationDAO;
import dao.TableDAO;
import model.Reservation;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * ReservationService - Business logic for reservations
 */
public class ReservationService {

    private ReservationDAO reservationDAO;
    private TableDAO       tableDAO;

    public ReservationService() {
        this.reservationDAO = new ReservationDAO();
        this.tableDAO       = new TableDAO();
    }

    /**
     * Book a table
     * @return "success" or error message
     */
    public String bookTable(int userId, int tableId, String dateStr, String timeStr,
                             int partySize, String specialRequests) {
        // Validate date
        Date date;
        try {
            date = Date.valueOf(dateStr); // expects "YYYY-MM-DD"
            // Cannot book in the past
            if (date.before(new Date(System.currentTimeMillis() - 86400000))) {
                return "Cannot book a date in the past.";
            }
        } catch (IllegalArgumentException e) {
            return "Invalid date format.";
        }

        // Validate time
        Time time;
        try {
            time = Time.valueOf(timeStr + ":00"); // expects "HH:MM"
        } catch (IllegalArgumentException e) {
            return "Invalid time format.";
        }

        // Check if table already booked at that time
        if (reservationDAO.isTableBooked(tableId, date, time)) {
            return "Sorry, this table is already booked at that time. Please choose another.";
        }

        // Create the reservation
        Reservation r = new Reservation(userId, tableId, date, time, partySize,
                                         specialRequests == null ? "" : specialRequests);
        int newId = reservationDAO.createReservation(r);

        if (newId > 0) {
            // Mark table as reserved
            tableDAO.updateTableStatus(tableId, "reserved");
            return "success";
        }
        return "Reservation failed. Please try again.";
    }

    /**
     * Cancel a reservation
     */
    public boolean cancelReservation(int reservationId, int tableId) {
        boolean cancelled = reservationDAO.cancelReservation(reservationId);
        if (cancelled) {
            tableDAO.updateTableStatus(tableId, "available");
        }
        return cancelled;
    }

    /**
     * Get reservations for logged-in user
     */
    public List<Reservation> getMyReservations(int userId) {
        return reservationDAO.getReservationsByUser(userId);
    }

    /**
     * Get all reservations (admin)
     */
    public List<Reservation> getAllReservations() {
        return reservationDAO.getAllReservations();
    }

    /**
     * Total active reservations count
     */
    public int getTotalReservations() {
        return reservationDAO.getTotalReservations();
    }
}
