package model;

import java.sql.Date;
import java.sql.Time;

/**
 * Reservation - Represents a table reservation (POJO)
 * Maps to the 'reservations' table in the database
 */
public class Reservation {
    private int    id;
    private int    userId;
    private int    tableId;
    private Date   reservationDate;
    private Time   reservationTime;
    private int    partySize;
    private String status; // "pending", "confirmed", "cancelled"
    private String specialRequests;

    // Extra fields for display (joined from other tables)
    private String userName;
    private int    tableNumber;

    // Default constructor
    public Reservation() {}

    // Constructor for creating a new reservation
    public Reservation(int userId, int tableId, Date date, Time time, int partySize, String specialRequests) {
        this.userId          = userId;
        this.tableId         = tableId;
        this.reservationDate = date;
        this.reservationTime = time;
        this.partySize       = partySize;
        this.specialRequests = specialRequests;
        this.status          = "confirmed";
    }

    // Getters and Setters
    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }

    public int getUserId()              { return userId; }
    public void setUserId(int userId)   { this.userId = userId; }

    public int getTableId()             { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }

    public Date getReservationDate()                    { return reservationDate; }
    public void setReservationDate(Date reservationDate){ this.reservationDate = reservationDate; }

    public Time getReservationTime()                    { return reservationTime; }
    public void setReservationTime(Time reservationTime){ this.reservationTime = reservationTime; }

    public int getPartySize()               { return partySize; }
    public void setPartySize(int partySize) { this.partySize = partySize; }

    public String getStatus()               { return status; }
    public void setStatus(String status)    { this.status = status; }

    public String getSpecialRequests()                      { return specialRequests; }
    public void setSpecialRequests(String specialRequests)  { this.specialRequests = specialRequests; }

    public String getUserName()                 { return userName; }
    public void setUserName(String userName)    { this.userName = userName; }

    public int getTableNumber()                 { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", table=" + tableNumber + ", date=" + reservationDate +
               ", time=" + reservationTime + ", party=" + partySize + ", status=" + status + "}";
    }
}
