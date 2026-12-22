package com.smartlibrary.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Initializes the SQLite database schema and populates sample data automatically.
 */
public class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    /**
     * Creates required tables if they do not exist and seeds sample data if empty.
     */
    public static void initialize() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Users table (stores both Admins and Students)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('ADMIN', 'STUDENT')),
                    roll_number TEXT,
                    department TEXT,
                    admin_code TEXT
                );
                """);

            // Books table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    book_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    author TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity >= 0),
                    available_quantity INTEGER NOT NULL CHECK(available_quantity >= 0)
                );
                """);

            // Borrow records table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS borrow_records (
                    record_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    book_id INTEGER NOT NULL,
                    student_id INTEGER NOT NULL,
                    borrow_date TEXT NOT NULL,
                    due_date TEXT NOT NULL,
                    return_date TEXT,
                    status TEXT NOT NULL CHECK(status IN ('ISSUED', 'RETURNED')),
                    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
                    FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
                """);

            seedSampleUsers(conn);
            seedSampleBooks(conn);
            seedSampleBorrowRecords(conn);
        }
    }

    private static boolean isTableEmpty(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void seedSampleUsers(Connection conn) throws SQLException {
        if (!isTableEmpty(conn, "users")) {
            return;
        }

        String sql = "INSERT INTO users (username, password, full_name, email, role, roll_number, department, admin_code) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Demo Admin
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.setString(3, "Dr. Rajesh Sharma");
            ps.setString(4, "admin@smartlibrary.edu");
            ps.setString(5, "ADMIN");
            ps.setString(6, null);
            ps.setString(7, null);
            ps.setString(8, "ADM-001");
            ps.executeUpdate();

            // Demo Student 1
            ps.setString(1, "student");
            ps.setString(2, "student123");
            ps.setString(3, "Aarav Patel");
            ps.setString(4, "aarav.patel@college.edu");
            ps.setString(5, "STUDENT");
            ps.setString(6, "FE-CS-101");
            ps.setString(7, "Computer Engineering");
            ps.setString(8, null);
            ps.executeUpdate();

            // Demo Student 2
            ps.setString(1, "priya");
            ps.setString(2, "priya123");
            ps.setString(3, "Priya Verma");
            ps.setString(4, "priya.verma@college.edu");
            ps.setString(5, "STUDENT");
            ps.setString(6, "FE-IT-102");
            ps.setString(7, "Information Technology");
            ps.setString(8, null);
            ps.executeUpdate();

            // Demo Student 3
            ps.setString(1, "rohan");
            ps.setString(2, "rohan123");
            ps.setString(3, "Rohan Kulkarni");
            ps.setString(4, "rohan.k@college.edu");
            ps.setString(5, "STUDENT");
            ps.setString(6, "FE-ME-103");
            ps.setString(7, "Mechanical Engineering");
            ps.setString(8, null);
            ps.executeUpdate();
        }
    }

    private static void seedSampleBooks(Connection conn) throws SQLException {
        if (!isTableEmpty(conn, "books")) {
            return;
        }

        String sql = "INSERT INTO books (title, author, category, quantity, available_quantity) VALUES (?, ?, ?, ?, ?)";
        Object[][] sampleBooks = {
            {"Head First Java", "Kathy Sierra & Bert Bates", "Programming", 5, 4},
            {"Effective Java", "Joshua Bloch", "Programming", 4, 4},
            {"Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", 3, 2},
            {"Clean Code", "Robert C. Martin", "Software Engineering", 4, 4},
            {"Engineering Mathematics I", "B.S. Grewal", "Mathematics", 6, 6},
            {"Engineering Physics", "M.N. Avadhanulu", "Physics", 5, 5},
            {"Database System Concepts", "Abraham Silberschatz", "Databases", 3, 3},
            {"Digital Logic and Computer Design", "M. Morris Mano", "Electronics", 4, 4}
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] book : sampleBooks) {
                ps.setString(1, (String) book[0]);
                ps.setString(2, (String) book[1]);
                ps.setString(3, (String) book[2]);
                ps.setInt(4, (Integer) book[3]);
                ps.setInt(5, (Integer) book[4]);
                ps.executeUpdate();
            }
        }
    }

    private static void seedSampleBorrowRecords(Connection conn) throws SQLException {
        if (!isTableEmpty(conn, "borrow_records")) {
            return;
        }

        LocalDate today = LocalDate.now();
        String sql = "INSERT INTO borrow_records (book_id, student_id, borrow_date, due_date, return_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Active issued record for student 1 (user_id=2, book_id=1)
            ps.setInt(1, 1);
            ps.setInt(2, 2);
            ps.setString(3, today.minusDays(3).toString());
            ps.setString(4, today.plusDays(11).toString());
            ps.setString(5, null);
            ps.setString(6, "ISSUED");
            ps.executeUpdate();

            // Active issued record for student 2 (user_id=3, book_id=3)
            ps.setInt(1, 3);
            ps.setInt(2, 3);
            ps.setString(3, today.minusDays(5).toString());
            ps.setString(4, today.plusDays(9).toString());
            ps.setString(5, null);
            ps.setString(6, "ISSUED");
            ps.executeUpdate();

            // Returned record for student 1 (user_id=2, book_id=4)
            ps.setInt(1, 4);
            ps.setInt(2, 2);
            ps.setString(3, today.minusDays(18).toString());
            ps.setString(4, today.minusDays(4).toString());
            ps.setString(5, today.minusDays(6).toString());
            ps.setString(6, "RETURNED");
            ps.executeUpdate();
        }
    }
}
