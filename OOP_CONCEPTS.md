# Object-Oriented Programming (OOP) Concepts Implementation

This document explains where each mandatory OOP concept is implemented in the **Smart Library Management System**.

---

## 1. Encapsulation
- **Where:** `User.java`, `Admin.java`, `Student.java`, `Book.java`, `BorrowRecord.java` (in `com.smartlibrary.model`)
- **How:** All model fields (`userId`, `username`, `password`, `bookId`, `title`, `quantity`, `availableQuantity`, etc.) are declared `private`. Controlled access is provided through `public` getter and setter methods. For example, `Book.setAvailableQuantity(int)` automatically recomputes the book's `status` (`"Available"` or `"Out of Stock"`).

## 2. Abstraction
- **Where:** `src/main/java/com/smartlibrary/model/User.java`
- **How:** `User` is declared as an `abstract class`, meaning it cannot be instantiated directly. It defines abstract methods `getDashboardTitle()` and `getRoleDescription()` that force every subclass to provide its own implementation.

## 3. Inheritance
- **Where:** `Admin.java` and `Student.java` (in `com.smartlibrary.model`)
- **How:** Both `Admin` and `Student` use `extends User` to inherit common attributes (`userId`, `username`, `password`, `fullName`, `email`, `role`) and methods from `User`, while adding role-specific fields (`adminCode` in `Admin`; `rollNumber`, `department`, `maxBorrowLimit` in `Student`).

## 4. Polymorphism (Method Overriding & Dynamic Dispatch)
- **Where:**
  - `Admin.java` and `Student.java` override `getDashboardTitle()`, `getRoleDescription()`, and `getDisplayGreeting()` from `User`.
  - `AuthService.login(...)` returns a `User` reference that holds either an `Admin` or `Student` object at runtime.
  - `LoginFrame.java` checks the runtime type (`Admin` vs `Student`) to launch the appropriate dashboard.

## 5. Interfaces
- **Where:**
  - `src/main/java/com/smartlibrary/service/LibraryOperations.java`
  - `src/main/java/com/smartlibrary/service/BorrowService.java`
- **How:** `LibraryOperations` defines the contract for borrowing and returning operations (`borrowBook`, `returnBook`, `isBookAvailable`, `getBorrowHistoryByStudent`). `BorrowService` implements `LibraryOperations` and provides the concrete JDBC/SQLite database logic.

## 6. Constructors
- **Where:** All model classes (`User`, `Admin`, `Student`, `Book`, `BorrowRecord`) and `DatabaseConnection`
- **How:** Default and parameterized constructors initialize objects cleanly when created from GUI forms or JDBC `ResultSet` rows. `Admin` and `Student` constructors use `super(...)` to invoke the `User` constructor. `DatabaseConnection` uses a `private` constructor to prevent instantiation.

## 7. Exception Handling
- **Where:**
  - `src/main/java/com/smartlibrary/exception/LibraryException.java`
  - `AuthService.java`, `BookService.java`, `BorrowService.java`
  - All GUI frames (`LoginFrame`, `AdminDashboardFrame`, `StudentDashboardFrame`)
- **How:** Custom checked exception `LibraryException` is thrown for business rule violations (invalid credentials, out-of-stock books, borrow limit exceeded, duplicate username, invalid quantity) and wrapped around `SQLException` errors. Database transactions use `try-catch-finally` with rollback on failure and `try-with-resources` for automatic resource cleanup. The GUI catches `LibraryException` and displays user-friendly error dialogs.
