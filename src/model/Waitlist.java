package model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Waitlist - Represents a waitlist entry (POJO)
 * Maps to the 'waitlist' table in the database
 */
public class Waitlist {
    private int       id;
    private int       userId;
    private int       partySize;
    private Date      preferredDate;
    private Time      preferredTime;
    private String    status; // "waiting", "notified", "removed"
    private Timestamp addedAt;

    // Extra field for display
    private String userName;

    // Default constructor
    public Waitlist() {}

    // Constructor for adding to waitlist
    public Waitlist(int userId, int partySize, Date preferredDate, Time preferredTime) {
        this.userId        = userId;
        this.partySize     = partySize;
        this.preferredDate = preferredDate;
        this.preferredTime = preferredTime;
        this.status        = "waiting";
    }

    // Getters and Setters
    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }

    public int getUserId()              { return userId; }
    public void setUserId(int userId)   { this.userId = userId; }

    public int getPartySize()               { return partySize; }
    public void setPartySize(int partySize) { this.partySize = partySize; }

    public Date getPreferredDate()                  { return preferredDate; }
    public void setPreferredDate(Date preferredDate){ this.preferredDate = preferredDate; }

    public Time getPreferredTime()                  { return preferredTime; }
    public void setPreferredTime(Time preferredTime){ this.preferredTime = preferredTime; }

    public String getStatus()               { return status; }
    public void setStatus(String status)    { this.status = status; }

    public Timestamp getAddedAt()               { return addedAt; }
    public void setAddedAt(Timestamp addedAt)   { this.addedAt = addedAt; }

    public String getUserName()                 { return userName; }
    public void setUserName(String userName)    { this.userName = userName; }

    @Override
    public String toString() {
        return "Waitlist{id=" + id + ", userId=" + userId + ", party=" + partySize +
               ", date=" + preferredDate + ", status=" + status + "}";
    }
}
