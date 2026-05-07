package model;

/**
 * User - Represents a user in the system (POJO)
 * Maps to the 'users' table in the database
 */
public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String role; // "customer" or "admin"

    // Default constructor
    public User() {}

    // Constructor for registration
    public User(String name, String email, String password, String phone) {
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
        this.role     = "customer";
    }

    // Full constructor
    public User(int id, String name, String email, String password, String phone, String role) {
        this.id       = id;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
        this.role     = role;
    }

    // Getters and Setters
    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }

    public String getName()             { return name; }
    public void setName(String name)    { this.name = name; }

    public String getEmail()            { return email; }
    public void setEmail(String email)  { this.email = email; }

    public String getPassword()                 { return password; }
    public void setPassword(String password)    { this.password = password; }

    public String getPhone()            { return phone; }
    public void setPhone(String phone)  { this.phone = phone; }

    public String getRole()             { return role; }
    public void setRole(String role)    { this.role = role; }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email + "', role='" + role + "'}";
    }
}
