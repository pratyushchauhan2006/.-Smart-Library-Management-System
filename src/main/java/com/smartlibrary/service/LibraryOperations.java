package com.smartlibrary.service;

import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.BorrowRecord;

import java.util.List;

/**
 * Interface defining core borrowing and returning operations.
 * Demonstrates the OOP Interface concept.
 */
public interface LibraryOperations {

    /**
     * Borrows a book for a given student.
     */
    BorrowRecord borrowBook(int studentId, int bookId) throws LibraryException;

    /**
     * Returns a previously borrowed book by its borrow record ID.
     */
    void returnBook(int recordId) throws LibraryException;

    /**
     * Checks whether at least one copy of the book is available.
     */
    boolean isBookAvailable(int bookId) throws LibraryException;

    /**
     * Retrieves borrowing history for a specific student.
     */
    List<BorrowRecord> getBorrowHistoryByStudent(int studentId) throws LibraryException;
}
