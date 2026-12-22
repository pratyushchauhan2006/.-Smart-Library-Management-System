# Smart Library Management System

A desktop **Smart Library Management System** built in **Java** using **Java Swing**, **JDBC**, **SQLite**, and **Maven** for a first-year engineering Object-Oriented Programming (OOP) project.

---

## Features

### 1. Login System
- Role-based authentication for **Admin** and **Student**.
- Clean dark blue & white login interface with quick-fill demo credential buttons.

### 2. Admin Dashboard
- **Dashboard Overview**: Live statistics cards (Total Book Titles, Available Copies, Registered Students, Currently Issued) and recent borrowing activity table.
- **Manage Books**: Add, update, delete, and search books by title or author.
- **Manage Students**: View registered students and register new student accounts.
- **Borrow & Return**: Issue available books to students, filter between all records and currently issued books, and process book returns.

### 3. Student Dashboard
- **Dashboard Overview**: Personal statistics cards and quick-return table for currently borrowed books.
- **Browse & Search Books**: Search books by title or author, filter by availability, and borrow books (14-day loan period, max 3 active books).
- **My Borrowing History**: View complete borrowing history and return active books.

---

## Demo Login Credentials

| Role    | Username  | Password     |
|---------|-----------|--------------|
| Admin   | `admin`   | `admin123`   |
| Student | `student` | `student123` |
| Student | `priya`   | `priya123`   |
| Student | `rohan`   | `rohan123`   |

> The SQLite database (`library.db`) is created and populated with sample books, users, and borrow records automatically on first launch.

---

## Project Structure

```text
javaproject/
├── pom.xml
├── README.md
├── OOP_CONCEPTS.md
└── src/
    ├── main/java/com/smartlibrary/
    │   ├── Main.java
    │   ├── exception/
    │   │   └── LibraryException.java
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Admin.java
    │   │   ├── Student.java
    │   │   ├── Book.java
    │   │   └── BorrowRecord.java
    │   ├── database/
    │   │   ├── DatabaseConnection.java
    │   │   └── DatabaseInitializer.java
    │   ├── service/
    │   │   ├── LibraryOperations.java
    │   │   ├── AuthService.java
    │   │   ├── BookService.java
    │   │   └── BorrowService.java
    │   └── gui/
    │       ├── Theme.java
    │       ├── LoginFrame.java
    │       ├── AdminDashboardFrame.java
    │       └── StudentDashboardFrame.java
    └── test/java/com/smartlibrary/
        └── LibrarySystemTest.java
```

---

## Installation & Running

### Prerequisites
- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.8+**
- (Optional) **IntelliJ IDEA**

### Run via Maven (Terminal)
```bash
# Compile and run tests
mvn test

# Run the desktop application
mvn compile exec:java
```

### Run in IntelliJ IDEA
1. Open IntelliJ IDEA and choose **Open** -> select the `javaproject` folder (`pom.xml` will be detected automatically as a Maven project).
2. Wait for Maven dependencies (`sqlite-jdbc`, `junit-jupiter`) to finish downloading.
3. Open `src/main/java/com/smartlibrary/Main.java` and click the green **Run** button.
