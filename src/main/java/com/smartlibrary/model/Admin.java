package com.smartlibrary.model;

/**
 * Admin subclass extending the abstract User class.
 * Demonstrates:
 * - Inheritance: Inherits common properties and methods from User.
 * - Polymorphism: Overrides abstract and concrete methods from User.
 */
public class Admin extends User {
    private String adminCode;

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(int userId, String username, String password, String fullName, String email, String adminCode) {
        super(userId, username, password, fullName, email, "ADMIN");
        this.adminCode = adminCode;
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Control Panel - Smart Library";
    }

    @Override
    public String getRoleDescription() {
        return "Library Administrator with full access to books, students, and borrow records.";
    }

    @Override
    public String getDisplayGreeting() {
        return "Administrator: " + getFullName() + " [" + (adminCode != null ? adminCode : "LIB-ADMIN") + "]";
    }

    public String getAdminCode() {
        return adminCode;
    }

    public void setAdminCode(String adminCode) {
        this.adminCode = adminCode;
    }
}
