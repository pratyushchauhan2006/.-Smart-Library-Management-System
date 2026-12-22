package com.smartlibrary;

import com.smartlibrary.database.DatabaseConnection;
import com.smartlibrary.database.DatabaseInitializer;
import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.gui.AdminDashboardFrame;
import com.smartlibrary.gui.LoginFrame;
import com.smartlibrary.gui.StudentDashboardFrame;
import com.smartlibrary.model.Admin;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.BorrowRecord;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.User;
import com.smartlibrary.service.AuthService;
import com.smartlibrary.service.BookService;
import com.smartlibrary.service.BorrowService;
import com.smartlibrary.service.LibraryOperations;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibrarySystemTest {
    private Path tempDbPath;
    private AuthService authService;
    private BookService bookService;
    private LibraryOperations borrowService;

    @BeforeEach
    void setUp() throws Exception {
        tempDbPath = Files.createTempFile("smart_library_test_", ".db");
        DatabaseConnection.setDbUrl("jdbc:sqlite:" + tempDbPath.toAbsolutePath());
        DatabaseInitializer.initialize();

        authService = new AuthService();
        bookService = new BookService();
        borrowService = new BorrowService();
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(tempDbPath);
    }

    @Test
    void testLoginAndPolymorphism() throws LibraryException {
        User admin = authService.login("admin", "admin123", "ADMIN");
        assertInstanceOf(Admin.class, admin);
        assertTrue(admin.getDashboardTitle().contains("Admin"));

        User student = authService.login("student", "student123", "STUDENT");
        assertInstanceOf(Student.class, student);
        assertTrue(student.getDashboardTitle().contains("Student"));

        assertThrows(LibraryException.class, () ->
            authService.login("admin", "wrongpass", "ADMIN")
        );
    }

    @Test
    void testBookCrudAndSearch() throws LibraryException {
        Book added = bookService.addBook("Java Concurrency in Practice", "Brian Goetz", "Programming", 3);
        assertTrue(added.getBookId() > 0);
        assertEquals("Available", added.getStatus());

        List<Book> foundByAuthor = bookService.searchBooks("Goetz");
        assertEquals(1, foundByAuthor.size());

        bookService.updateBook(added.getBookId(), "Java Concurrency in Practice", "Brian Goetz", "Concurrency", 5);
        Book updated = bookService.getBookById(added.getBookId());
        assertEquals(5, updated.getQuantity());
        assertEquals("Concurrency", updated.getCategory());

        bookService.deleteBook(added.getBookId());
        assertThrows(LibraryException.class, () -> bookService.getBookById(added.getBookId()));
    }

    @Test
    void testRegisterStudentAndBorrowReturnFlow() throws LibraryException {
        Student newStudent = authService.registerStudent(
            "neha", "neha123", "Neha Singh", "neha@college.edu", "FE-CS-199", "Computer Engineering"
        );
        assertTrue(newStudent.getUserId() > 0);

        Book book = bookService.addBook("Data Structures in Java", "Robert Lafore", "CS", 1);
        assertTrue(borrowService.isBookAvailable(book.getBookId()));

        BorrowRecord record = borrowService.borrowBook(newStudent.getUserId(), book.getBookId());
        assertEquals("ISSUED", record.getStatus());
        assertFalse(borrowService.isBookAvailable(book.getBookId()));

        // Out of stock check
        assertThrows(LibraryException.class, () ->
            borrowService.borrowBook(2, book.getBookId())
        );

        // Return book
        borrowService.returnBook(record.getRecordId());
        assertTrue(borrowService.isBookAvailable(book.getBookId()));

        List<BorrowRecord> history = borrowService.getBorrowHistoryByStudent(newStudent.getUserId());
        assertEquals(1, history.size());
        assertEquals("RETURNED", history.get(0).getStatus());
    }

    @Test
    void testGuiFramesConstructWithoutErrors() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        Admin admin = (Admin) authService.login("admin", "admin123", "ADMIN");
        Student student = (Student) authService.login("student", "student123", "STUDENT");

        SwingUtilities.invokeAndWait(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.dispose();

            AdminDashboardFrame adminFrame = new AdminDashboardFrame(admin);
            adminFrame.dispose();

            StudentDashboardFrame studentFrame = new StudentDashboardFrame(student);
            studentFrame.dispose();
        });
    }
}
