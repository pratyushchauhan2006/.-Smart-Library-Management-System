package com.smartlibrary.model;

/**
 * Represents a Book entity in the library.
 * Demonstrates Encapsulation and Constructors.
 */
public class Book {
    private int bookId;
    private String title;
    private String author;
    private String category;
    private int quantity;
    private int availableQuantity;
    private String status;

    public Book() {
    }

    public Book(int bookId, String title, String author, String category, int quantity, int availableQuantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
        this.status = computeStatus();
    }

    public Book(String title, String author, String category, int quantity) {
        this(0, title, author, category, quantity, quantity);
    }

    public String computeStatus() {
        return availableQuantity > 0 ? "Available" : "Out of Stock";
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
        this.status = computeStatus();
    }

    public String getStatus() {
        return status != null ? status : computeStatus();
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
