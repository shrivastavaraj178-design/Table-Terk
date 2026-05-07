package service;

import dao.UserDAO;
import model.User;
import util.Validator;

/**
 * AuthService - Business logic for authentication (Login & Register)
 * Keeps UI separate from database operations
 */
public class AuthService {

    private UserDAO userDAO;
    // Logged-in user is stored here (session)
    private static User currentUser = null;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Login logic
     * @return User if successful, null otherwise
     */
    public User login(String email, String password) {
        // Validate inputs
        if (!Validator.isNotEmpty(email) || !Validator.isNotEmpty(password)) {
            return null;
        }
        User user = userDAO.loginUser(email.trim(), password.trim());
        if (user != null) {
            currentUser = user; // Save session
        }
        return user;
    }

    /**
     * Registration logic
     * @return "success" or an error message
     */
    public String register(String name, String email, String password, String confirmPassword, String phone) {
        // Validate name
        if (!Validator.isValidName(name)) {
            return "Name must be 2-100 letters only.";
        }
        // Validate email
        if (!Validator.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        // Validate password
        if (!Validator.isValidPassword(password)) {
            return "Password must be at least 6 characters.";
        }
        // Confirm password
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        // Validate phone
        if (!Validator.isValidPhone(phone)) {
            return "Phone must be 10 digits.";
        }
        // Check if email already used
        if (userDAO.emailExists(email.trim())) {
            return "This email is already registered.";
        }
        // Create user
        User newUser = new User(name.trim(), email.trim(), password.trim(), phone.trim());
        boolean success = userDAO.registerUser(newUser);
        return success ? "success" : "Registration failed. Please try again.";
    }

    /**
     * Logout - clear the session
     */
    public static void logout() {
        currentUser = null;
    }

    /**
     * Get the currently logged-in user
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if anyone is logged in
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
