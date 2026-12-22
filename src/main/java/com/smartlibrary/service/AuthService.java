package com.smartlibrary.service;

import com.smartlibrary.database.DatabaseConnection;
import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.Admin;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles user authentication and student registration.
 * Returns polymorphic User instances (Admin or Student).
 */
public class AuthService {

    /**
     * Authenticates a user by username, password, and expected role.
     * Demonstrates Polymorphism by returning a User reference holding Admin or Student.
     */
    public User login(String username, String password, String role) throws LibraryException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new LibraryException("Username and password are required.");
        }

        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password);
            ps.setString(3, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if ("ADMIN".equals(role)) {
                        return new Admin(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("admin_code")
                        );
                    } else {
                        return new Student(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("roll_number"),
                            rs.getString("department")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Database error during login: " + e.getMessage(), e);
        }

        throw new LibraryException("Invalid " + role.toLowerCase() + " credentials. Please try again.");
    }

    /**
     * Registers a new student account in the database.
     */
    public Student registerStudent(String username, String password, String fullName,
                                   String email, String rollNumber, String department) throws LibraryException {
        if (isBlank(username) || isBlank(password) || isBlank(fullName)
                || isBlank(email) || isBlank(rollNumber) || isBlank(department)) {
            throw new LibraryException("All student registration fields are required.");
        }

        String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password, full_name, email, role, roll_number, department) "
                         + "VALUES (?, ?, ?, ?, 'STUDENT', ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, username.trim());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new LibraryException("Username '" + username.trim() + "' is already taken.");
                    }
                }
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, username.trim());
                insertPs.setString(2, password);
                insertPs.setString(3, fullName.trim());
                insertPs.setString(4, email.trim());
                insertPs.setString(5, rollNumber.trim());
                insertPs.setString(6, department.trim());
                insertPs.executeUpdate();

                try (ResultSet keys = insertPs.getGeneratedKeys()) {
                    int id = keys.next() ? keys.getInt(1) : 0;
                    return new Student(id, username.trim(), password, fullName.trim(),
                                       email.trim(), rollNumber.trim(), department.trim());
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to register student: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all registered students.
     */
    public List<Student> getAllStudents() throws LibraryException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'STUDENT' ORDER BY user_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("roll_number"),
                    rs.getString("department")
                ));
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to load students: " + e.getMessage(), e);
        }
        return students;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
