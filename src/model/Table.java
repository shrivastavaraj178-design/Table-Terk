package model;

/**
 * Table - Represents a restaurant table (POJO)
 * Maps to the 'restaurant_tables' table in the database
 */
public class Table {
    private int    id;
    private int    tableNumber;
    private int    capacity;
    private String location;
    private String status; // "available", "reserved", "occupied"

    // Default constructor
    public Table() {}

    // Constructor
    public Table(int id, int tableNumber, int capacity, String location, String status) {
        this.id          = id;
        this.tableNumber = tableNumber;
        this.capacity    = capacity;
        this.location    = location;
        this.status      = status;
    }

    // Getters and Setters
    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }

    public int getTableNumber()                     { return tableNumber; }
    public void setTableNumber(int tableNumber)     { this.tableNumber = tableNumber; }

    public int getCapacity()                { return capacity; }
    public void setCapacity(int capacity)   { this.capacity = capacity; }

    public String getLocation()                 { return location; }
    public void setLocation(String location)    { this.location = location; }

    public String getStatus()               { return status; }
    public void setStatus(String status)    { this.status = status; }

    public boolean isAvailable() {
        return "available".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "Table #" + tableNumber + " (Seats " + capacity + ") - " + location + " [" + status + "]";
    }
}
