package com.smartlibrary.model;

/**
 * Abstract superclass representing a generic user in the Smart Library Management System.
 * Demonstrates:
 * - Abstraction: Cannot be instantiated directly; defines abstract methods for subclasses.
 * - Encapsulation: Private fields accessed via public getters and setters.
 * - Constructors: Initializes common user attributes.
 */
public abstract class User {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String role;

    // Default constructor
    public User() {
    }

    // Parameterized constructor for object initialization
    public User(int userId, String username, String password, String fullName, String email, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    // Abstract methods to be implemented by subclasses (Abstraction & Polymorphism)
    public abstract String getDashboardTitle();

    public abstract String getRoleDescription();

    // Concrete method that can be overridden by subclasses (Polymorphism)
    public String getDisplayGreeting() {
        return "Welcome, " + fullName + " (" + role + ")";
    }

    // Encapsulation: Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
