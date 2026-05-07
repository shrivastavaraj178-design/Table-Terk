package service;

import dao.TableDAO;
import model.Table;
import java.util.List;

/**
 * TableService - Business logic for table management
 */
public class TableService {

    private TableDAO tableDAO;

    public TableService() {
        this.tableDAO = new TableDAO();
    }

    /**
     * Get all tables
     */
    public List<Table> getAllTables() {
        return tableDAO.getAllTables();
    }

    /**
     * Get tables available for a given party size
     */
    public List<Table> getAvailableTablesForParty(int partySize) {
        return tableDAO.getAvailableTables(partySize);
    }

    /**
     * Mark a table as reserved
     */
    public boolean markAsReserved(int tableId) {
        return tableDAO.updateTableStatus(tableId, "reserved");
    }

    /**
     * Mark a table as available again (when reservation cancelled)
     */
    public boolean markAsAvailable(int tableId) {
        return tableDAO.updateTableStatus(tableId, "available");
    }

    /**
     * Add a new table (admin)
     * @return "success" or error message
     */
    public String addTable(String tableNumberStr, String capacityStr, String location) {
        // Validate inputs
        if (!isInteger(tableNumberStr)) return "Table number must be a number.";
        if (!isInteger(capacityStr))    return "Capacity must be a number.";
        if (location == null || location.trim().isEmpty()) return "Location cannot be empty.";

        int tableNumber = Integer.parseInt(tableNumberStr);
        int capacity    = Integer.parseInt(capacityStr);

        if (tableNumber <= 0) return "Table number must be positive.";
        if (capacity <= 0 || capacity > 30) return "Capacity must be between 1 and 30.";

        Table t = new Table();
        t.setTableNumber(tableNumber);
        t.setCapacity(capacity);
        t.setLocation(location.trim());

        return tableDAO.addTable(t) ? "success" : "Failed to add table. Table number may already exist.";
    }

    /**
     * Delete a table (admin)
     */
    public boolean deleteTable(int tableId) {
        return tableDAO.deleteTable(tableId);
    }

    /**
     * Count available tables
     */
    public int countAvailableTables() {
        return tableDAO.countAvailableTables();
    }

    private boolean isInteger(String s) {
        try { Integer.parseInt(s.trim()); return true; }
        catch (NumberFormatException e) { return false; }
    }
}
