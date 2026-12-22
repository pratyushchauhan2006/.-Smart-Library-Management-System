package com.smartlibrary.service;

import com.smartlibrary.database.DatabaseConnection;
import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.BorrowRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements LibraryOperations to handle borrowing and returning books.
 * Demonstrates Interface Implementation and Exception Handling.
 */
public class BorrowService implements LibraryOperations {
    private static final int DEFAULT_LOAN_DAYS = 14;
    private static final int MAX_ACTIVE_BORROWS = 3;

    @Override
    public BorrowRecord borrowBook(int studentId, int bookId) throws LibraryException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Check book availability
            String bookSql = "SELECT title, available_quantity FROM books WHERE book_id = ?";
            String bookTitle;
            int available;
            try (PreparedStatement ps = conn.prepareStatement(bookSql)) {
                ps.setInt(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new LibraryException("Book not found (ID: " + bookId + ").");
                    }
                    bookTitle = rs.getString("title");
                    available = rs.getInt("available_quantity");
                }
            }
            if (available <= 0) {
                throw new LibraryException("'" + bookTitle + "' is currently out of stock.");
            }

            // 2. Check student exists and get name
            String studentSql = "SELECT full_name FROM users WHERE user_id = ? AND role = 'STUDENT'";
            String studentName;
            try (PreparedStatement ps = conn.prepareStatement(studentSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new LibraryException("Student not found (ID: " + studentId + ").");
                    }
                    studentName = rs.getString("full_name");
                }
            }

            // 3. Check if student already has this book issued
            String dupSql = "SELECT COUNT(*) FROM borrow_records WHERE student_id = ? AND book_id = ? AND status = 'ISSUED'";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, studentId);
                ps.setInt(2, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new LibraryException("You have already borrowed '" + bookTitle + "'. Return it first.");
                    }
                }
            }

            // 4. Check max active borrows limit
            String limitSql = "SELECT COUNT(*) FROM borrow_records WHERE student_id = ? AND status = 'ISSUED'";
            try (PreparedStatement ps = conn.prepareStatement(limitSql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= MAX_ACTIVE_BORROWS) {
                        throw new LibraryException("Borrow limit reached (maximum " + MAX_ACTIVE_BORROWS + " active books).");
                    }
                }
            }

            // 5. Decrement available quantity
            String updateBookSql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE book_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateBookSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            // 6. Insert borrow record
            LocalDate borrowDate = LocalDate.now();
            LocalDate dueDate = borrowDate.plusDays(DEFAULT_LOAN_DAYS);
            String insertSql = "INSERT INTO borrow_records (book_id, student_id, borrow_date, due_date, return_date, status) "
                             + "VALUES (?, ?, ?, ?, NULL, 'ISSUED')";
            int recordId;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, bookId);
                ps.setInt(2, studentId);
                ps.setString(3, borrowDate.toString());
                ps.setString(4, dueDate.toString());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    recordId = keys.next() ? keys.getInt(1) : 0;
                }
            }

            conn.commit();
            return new BorrowRecord(recordId, bookId, bookTitle, studentId, studentName,
                                    borrowDate.toString(), dueDate.toString(), null, "ISSUED");
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new LibraryException("Failed to borrow book: " + e.getMessage(), e);
        } catch (LibraryException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public void returnBook(int recordId) throws LibraryException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String findSql = "SELECT book_id, status FROM borrow_records WHERE record_id = ?";
            int bookId;
            String status;
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, recordId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new LibraryException("Borrow record not found (ID: " + recordId + ").");
                    }
                    bookId = rs.getInt("book_id");
                    status = rs.getString("status");
                }
            }

            if ("RETURNED".equals(status)) {
                throw new LibraryException("This book has already been returned.");
            }

            String updateRecordSql = "UPDATE borrow_records SET return_date = ?, status = 'RETURNED' WHERE record_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateRecordSql)) {
                ps.setString(1, LocalDate.now().toString());
                ps.setInt(2, recordId);
                ps.executeUpdate();
            }

            String updateBookSql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE book_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateBookSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new LibraryException("Failed to return book: " + e.getMessage(), e);
        } catch (LibraryException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public boolean isBookAvailable(int bookId) throws LibraryException {
        String sql = "SELECT available_quantity FROM books WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("available_quantity") > 0;
            }
        } catch (SQLException e) {
            throw new LibraryException("Error checking book availability: " + e.getMessage(), e);
        }
    }

    @Override
    public List<BorrowRecord> getBorrowHistoryByStudent(int studentId) throws LibraryException {
        String sql = baseRecordQuery() + " WHERE br.student_id = ? ORDER BY br.record_id DESC";
        return queryRecords(sql, studentId);
    }

    public List<BorrowRecord> getActiveBorrowsByStudent(int studentId) throws LibraryException {
        String sql = baseRecordQuery() + " WHERE br.student_id = ? AND br.status = 'ISSUED' ORDER BY br.record_id DESC";
        return queryRecords(sql, studentId);
    }

    public List<BorrowRecord> getAllBorrowRecords() throws LibraryException {
        String sql = baseRecordQuery() + " ORDER BY br.record_id DESC";
        return queryRecords(sql, null);
    }

    public List<BorrowRecord> getIssuedBorrowRecords() throws LibraryException {
        String sql = baseRecordQuery() + " WHERE br.status = 'ISSUED' ORDER BY br.record_id DESC";
        return queryRecords(sql, null);
    }

    private String baseRecordQuery() {
        return "SELECT br.record_id, br.book_id, b.title AS book_title, br.student_id, "
             + "u.full_name AS student_name, br.borrow_date, br.due_date, br.return_date, br.status "
             + "FROM borrow_records br "
             + "JOIN books b ON br.book_id = b.book_id "
             + "JOIN users u ON br.student_id = u.user_id";
    }

    private List<BorrowRecord> queryRecords(String sql, Integer studentId) throws LibraryException {
        List<BorrowRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (studentId != null) {
                ps.setInt(1, studentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new BorrowRecord(
                        rs.getInt("record_id"),
                        rs.getInt("book_id"),
                        rs.getString("book_title"),
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("borrow_date"),
                        rs.getString("due_date"),
                        rs.getString("return_date"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to fetch borrow records: " + e.getMessage(), e);
        }
        return records;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
