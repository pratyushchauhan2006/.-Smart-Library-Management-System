package com.smartlibrary.service;

import com.smartlibrary.database.DatabaseConnection;
import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing books (CRUD operations, search, and statistics).
 */
public class BookService {

    public Book addBook(String title, String author, String category, int quantity) throws LibraryException {
        validateBookFields(title, author, category, quantity);

        String sql = "INSERT INTO books (title, author, category, quantity, available_quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, title.trim());
            ps.setString(2, author.trim());
            ps.setString(3, category.trim());
            ps.setInt(4, quantity);
            ps.setInt(5, quantity);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new Book(id, title.trim(), author.trim(), category.trim(), quantity, quantity);
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to add book: " + e.getMessage(), e);
        }
    }

    public void updateBook(int bookId, String title, String author, String category, int newQuantity) throws LibraryException {
        validateBookFields(title, author, category, newQuantity);

        Book existing = getBookById(bookId);
        int issuedCount = existing.getQuantity() - existing.getAvailableQuantity();
        if (newQuantity < issuedCount) {
            throw new LibraryException("Cannot reduce quantity below currently issued copies (" + issuedCount + ").");
        }
        int newAvailable = newQuantity - issuedCount;

        String sql = "UPDATE books SET title = ?, author = ?, category = ?, quantity = ?, available_quantity = ? WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title.trim());
            ps.setString(2, author.trim());
            ps.setString(3, category.trim());
            ps.setInt(4, newQuantity);
            ps.setInt(5, newAvailable);
            ps.setInt(6, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Failed to update book: " + e.getMessage(), e);
        }
    }

    public void deleteBook(int bookId) throws LibraryException {
        String checkIssuedSql = "SELECT COUNT(*) FROM borrow_records WHERE book_id = ? AND status = 'ISSUED'";
        String deleteSql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkIssuedSql)) {
                checkPs.setInt(1, bookId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new LibraryException("Cannot delete a book that currently has issued copies.");
                    }
                }
            }

            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                deletePs.setInt(1, bookId);
                int affected = deletePs.executeUpdate();
                if (affected == 0) {
                    throw new LibraryException("Book not found with ID: " + bookId);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to delete book: " + e.getMessage(), e);
        }
    }

    public Book getBookById(int bookId) throws LibraryException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBook(rs);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to find book: " + e.getMessage(), e);
        }
        throw new LibraryException("Book not found with ID: " + bookId);
    }

    public List<Book> getAllBooks() throws LibraryException {
        return queryBooks("SELECT * FROM books ORDER BY book_id ASC", null);
    }

    public List<Book> getAvailableBooks() throws LibraryException {
        return queryBooks("SELECT * FROM books WHERE available_quantity > 0 ORDER BY book_id ASC", null);
    }

    public List<Book> searchBooks(String keyword) throws LibraryException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        String pattern = "%" + keyword.trim() + "%";
        return queryBooks(
            "SELECT * FROM books WHERE LOWER(title) LIKE LOWER(?) OR LOWER(author) LIKE LOWER(?) ORDER BY book_id ASC",
            pattern
        );
    }

    private List<Book> queryBooks(String sql, String pattern) throws LibraryException {
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRowToBook(rs));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Failed to load books: " + e.getMessage(), e);
        }
        return books;
    }

    private Book mapRowToBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("book_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("category"),
            rs.getInt("quantity"),
            rs.getInt("available_quantity")
        );
    }

    private void validateBookFields(String title, String author, String category, int quantity) throws LibraryException {
        if (title == null || title.trim().isEmpty()
                || author == null || author.trim().isEmpty()
                || category == null || category.trim().isEmpty()) {
            throw new LibraryException("Title, author, and category are required.");
        }
        if (quantity < 1) {
            throw new LibraryException("Quantity must be at least 1.");
        }
    }
}
