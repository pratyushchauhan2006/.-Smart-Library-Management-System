package com.smartlibrary.model;

/**
 * Student subclass extending the abstract User class.
 * Demonstrates:
 * - Inheritance: Inherits common fields and methods from User.
 * - Encapsulation: Private student-specific fields with getters and setters.
 * - Polymorphism: Overrides methods from User to provide student-specific behavior.
 */
public class Student extends User {
    private String rollNumber;
    private String department;
    private int maxBorrowLimit;

    public Student() {
        super();
        setRole("STUDENT");
        this.maxBorrowLimit = 3;
    }

    public Student(int userId, String username, String password, String fullName, String email,
                   String rollNumber, String department) {
        super(userId, username, password, fullName, email, "STUDENT");
        this.rollNumber = rollNumber;
        this.department = department;
        this.maxBorrowLimit = 3;
    }

    @Override
    public String getDashboardTitle() {
        return "Student Portal - Smart Library";
    }

    @Override
    public String getRoleDescription() {
        return "Student Member (" + department + ") - Roll No: " + rollNumber;
    }

    @Override
    public String getDisplayGreeting() {
        return "Hello, " + getFullName() + " (" + rollNumber + ")";
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public void setMaxBorrowLimit(int maxBorrowLimit) {
        this.maxBorrowLimit = maxBorrowLimit;
    }
}
