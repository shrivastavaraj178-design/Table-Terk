package util;

/**
 * Validator - Helper methods for input validation
 */
public class Validator {

    // Private constructor - utility class, no instantiation
    private Validator() {}

    /**
     * Check if email format is valid
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Check if password is at least 6 characters
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Check if name is not empty and only contains letters/spaces
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return name.matches("^[A-Za-z ]{2,100}$");
    }

    /**
     * Check if phone number is valid (10 digits)
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        String digits = phone.replaceAll("[^0-9]", "");
        return digits.length() == 10;
    }

    /**
     * Check if party size is between 1 and 20
     */
    public static boolean isValidPartySize(int size) {
        return size >= 1 && size <= 20;
    }

    /**
     * Check if a string is a valid integer
     */
    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if a field is not empty
     */
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
