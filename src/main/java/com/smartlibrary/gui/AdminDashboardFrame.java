package com.smartlibrary.gui;

import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.Admin;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.BorrowRecord;
import com.smartlibrary.model.Student;
import com.smartlibrary.service.AuthService;
import com.smartlibrary.service.BookService;
import com.smartlibrary.service.BorrowService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Admin Dashboard GUI with sidebar navigation, statistics cards,
 * book management, student registration, and borrow/return management.
 */
public class AdminDashboardFrame extends JFrame {
    private final Admin admin;
    private final BookService bookService = new BookService();
    private final AuthService authService = new AuthService();
    private final BorrowService borrowService = new BorrowService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Sidebar buttons
    private JButton navOverviewBtn;
    private JButton navBooksBtn;
    private JButton navStudentsBtn;
    private JButton navBorrowBtn;

    // Overview stats
    private final JLabel totalTitlesLbl = new JLabel("0");
    private final JLabel availableCopiesLbl = new JLabel("0");
    private final JLabel totalStudentsLbl = new JLabel("0");
    private final JLabel issuedBooksLbl = new JLabel("0");
    private DefaultTableModel overviewBorrowModel;

    // Manage Books
    private DefaultTableModel booksTableModel;
    private JTable booksTable;
    private JTextField bookSearchField;
    private JTextField bookIdField;
    private JTextField bookTitleField;
    private JTextField bookAuthorField;
    private JTextField bookCategoryField;
    private JTextField bookQuantityField;

    // Manage Students
    private DefaultTableModel studentsTableModel;
    private JTextField stuUsernameField;
    private JPasswordField stuPasswordField;
    private JTextField stuFullNameField;
    private JTextField stuEmailField;
    private JTextField stuRollField;
    private JTextField stuDeptField;

    // Borrow & Return
    private DefaultTableModel borrowTableModel;
    private JTable borrowTable;
    private JComboBox<StudentItem> issueStudentCombo;
    private JComboBox<BookItem> issueBookCombo;
    private boolean showIssuedOnly = false;

    public AdminDashboardFrame(Admin admin) {
        this.admin = admin;
        setTitle(admin.getDashboardTitle());
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(Theme.BG_LIGHT);
        contentPanel.add(createOverviewPanel(), "OVERVIEW");
        contentPanel.add(createBooksPanel(), "BOOKS");
        contentPanel.add(createStudentsPanel(), "STUDENTS");
        contentPanel.add(createBorrowPanel(), "BORROW");

        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        switchTab("OVERVIEW", navOverviewBtn);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel brand = new JLabel("  SMART LIBRARY");
        brand.setFont(Theme.FONT_SUBTITLE);
        brand.setForeground(Theme.WHITE);

        JLabel role = new JLabel("   Admin Control Panel");
        role.setFont(Theme.FONT_SMALL);
        role.setForeground(new Color(147, 197, 253));

        navOverviewBtn = Theme.createSidebarButton("Dashboard Overview");
        navBooksBtn = Theme.createSidebarButton("Manage Books");
        navStudentsBtn = Theme.createSidebarButton("Manage Students");
        navBorrowBtn = Theme.createSidebarButton("Borrow & Return");

        navOverviewBtn.addActionListener(e -> switchTab("OVERVIEW", navOverviewBtn));
        navBooksBtn.addActionListener(e -> switchTab("BOOKS", navBooksBtn));
        navStudentsBtn.addActionListener(e -> switchTab("STUDENTS", navStudentsBtn));
        navBorrowBtn.addActionListener(e -> switchTab("BORROW", navBorrowBtn));

        JLabel userLbl = new JLabel("<html><div style='width:180px;'>" + admin.getDisplayGreeting() + "</div></html>");
        userLbl.setFont(Theme.FONT_SMALL);
        userLbl.setForeground(new Color(203, 213, 225));
        userLbl.setBorder(BorderFactory.createEmptyBorder(0, 18, 10, 18));

        JButton logoutBtn = Theme.createDangerButton("Logout");
        logoutBtn.setMaximumSize(new Dimension(195, 38));
        logoutBtn.addActionListener(e -> {
            if (Theme.confirm(this, "Are you sure you want to logout?")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        JPanel logoutWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        logoutWrap.setOpaque(false);
        logoutWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        logoutWrap.add(logoutBtn);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(role);
        sidebar.add(Box.createVerticalStrut(28));
        sidebar.add(navOverviewBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBooksBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navStudentsBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBorrowBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(userLbl);
        sidebar.add(logoutWrap);

        return sidebar;
    }

    private void switchTab(String cardName, JButton activeBtn) {
        Theme.setSidebarButtonActive(navOverviewBtn, activeBtn == navOverviewBtn);
        Theme.setSidebarButtonActive(navBooksBtn, activeBtn == navBooksBtn);
        Theme.setSidebarButtonActive(navStudentsBtn, activeBtn == navStudentsBtn);
        Theme.setSidebarButtonActive(navBorrowBtn, activeBtn == navBorrowBtn);

        cardLayout.show(contentPanel, cardName);

        switch (cardName) {
            case "OVERVIEW" -> refreshOverview();
            case "BOOKS" -> refreshBooksTable("");
            case "STUDENTS" -> refreshStudentsTable();
            case "BORROW" -> refreshBorrowPanel();
        }
    }

    // ==================== 1. OVERVIEW PANEL ====================
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);
        JLabel sub = new JLabel(admin.getRoleDescription());
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(Theme.createStatCard("Total Book Titles", totalTitlesLbl, Theme.BLUE_ACCENT));
        statsGrid.add(Theme.createStatCard("Available Copies", availableCopiesLbl, Theme.SUCCESS_GREEN));
        statsGrid.add(Theme.createStatCard("Registered Students", totalStudentsLbl, Theme.NAVY_PRIMARY));
        statsGrid.add(Theme.createStatCard("Currently Issued", issuedBooksLbl, Theme.WARNING_AMBER));

        JPanel topWrap = new JPanel(new BorderLayout(0, 18));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(statsGrid, BorderLayout.CENTER);

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel recentTitle = new JLabel("Recent Borrowing Activity");
        recentTitle.setFont(Theme.FONT_SUBTITLE);
        recentTitle.setForeground(Theme.NAVY_DARK);

        overviewBorrowModel = new DefaultTableModel(
            new String[]{"Record ID", "Book Title", "Student", "Borrow Date", "Due Date", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentTable = new JTable(overviewBorrowModel);
        Theme.styleTable(recentTable);

        tableCard.add(recentTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        panel.add(topWrap, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshOverview() {
        try {
            List<Book> books = bookService.getAllBooks();
            List<Student> students = authService.getAllStudents();
            List<BorrowRecord> allRecords = borrowService.getAllBorrowRecords();
            List<BorrowRecord> issuedRecords = borrowService.getIssuedBorrowRecords();

            int availableCopies = books.stream().mapToInt(Book::getAvailableQuantity).sum();
            totalTitlesLbl.setText(String.valueOf(books.size()));
            availableCopiesLbl.setText(String.valueOf(availableCopies));
            totalStudentsLbl.setText(String.valueOf(students.size()));
            issuedBooksLbl.setText(String.valueOf(issuedRecords.size()));

            overviewBorrowModel.setRowCount(0);
            for (BorrowRecord r : allRecords) {
                overviewBorrowModel.addRow(new Object[]{
                    r.getRecordId(), r.getBookTitle(), r.getStudentName(),
                    r.getBorrowDate(), r.getDueDate(), r.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    // ==================== 2. MANAGE BOOKS PANEL ====================
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header + Search
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        JLabel title = new JLabel("Manage Books");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        bookSearchField = Theme.createTextField();
        bookSearchField.setPreferredSize(new Dimension(230, 36));
        bookSearchField.addActionListener(e -> refreshBooksTable(bookSearchField.getText()));
        JButton searchBtn = Theme.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> refreshBooksTable(bookSearchField.getText()));
        JButton resetBtn = Theme.createSecondaryButton("Show All");
        resetBtn.addActionListener(e -> {
            bookSearchField.setText("");
            refreshBooksTable("");
        });
        searchPanel.add(bookSearchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        // Books Table
        booksTableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Category", "Total Qty", "Available", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(booksTableModel);
        Theme.styleTable(booksTable);
        booksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && booksTable.getSelectedRow() != -1) {
                int row = booksTable.getSelectedRow();
                bookIdField.setText(booksTableModel.getValueAt(row, 0).toString());
                bookTitleField.setText(booksTableModel.getValueAt(row, 1).toString());
                bookAuthorField.setText(booksTableModel.getValueAt(row, 2).toString());
                bookCategoryField.setText(booksTableModel.getValueAt(row, 3).toString());
                bookQuantityField.setText(booksTableModel.getValueAt(row, 4).toString());
            }
        });

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        // Right Form Card
        JPanel formCard = Theme.createCardPanel();
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel formTitle = new JLabel("Book Details");
        formTitle.setFont(Theme.FONT_SUBTITLE);
        formTitle.setForeground(Theme.NAVY_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(formTitle, gbc);

        bookIdField = Theme.createTextField();
        bookIdField.setEditable(false);
        bookIdField.setBackground(Theme.BG_LIGHT);
        bookTitleField = Theme.createTextField();
        bookAuthorField = Theme.createTextField();
        bookCategoryField = Theme.createTextField();
        bookQuantityField = Theme.createTextField();

        int y = 1;
        y = addFormRow(formCard, gbc, y, "Book ID (Auto)", bookIdField);
        y = addFormRow(formCard, gbc, y, "Book Title", bookTitleField);
        y = addFormRow(formCard, gbc, y, "Author Name", bookAuthorField);
        y = addFormRow(formCard, gbc, y, "Category", bookCategoryField);
        y = addFormRow(formCard, gbc, y, "Total Quantity", bookQuantityField);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        JButton addBtn = Theme.createSuccessButton("Add Book");
        JButton updateBtn = Theme.createPrimaryButton("Update");
        JButton deleteBtn = Theme.createDangerButton("Delete");
        JButton clearBtn = Theme.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> handleAddBook());
        updateBtn.addActionListener(e -> handleUpdateBook());
        deleteBtn.addActionListener(e -> handleDeleteBook());
        clearBtn.addActionListener(e -> clearBookForm());

        btnGrid.add(addBtn);
        btnGrid.add(updateBtn);
        btnGrid.add(deleteBtn);
        btnGrid.add(clearBtn);

        gbc.gridy = y;
        gbc.insets = new Insets(14, 0, 0, 0);
        formCard.add(btnGrid, gbc);

        gbc.gridy = y + 1;
        gbc.weighty = 1.0;
        formCard.add(Box.createVerticalGlue(), gbc);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.EAST);
        return panel;
    }

    private void refreshBooksTable(String keyword) {
        try {
            List<Book> books = (keyword == null || keyword.trim().isEmpty())
                ? bookService.getAllBooks()
                : bookService.searchBooks(keyword);
            booksTableModel.setRowCount(0);
            for (Book b : books) {
                booksTableModel.addRow(new Object[]{
                    b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    b.getQuantity(), b.getAvailableQuantity(), b.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAddBook() {
        try {
            int qty = Integer.parseInt(bookQuantityField.getText().trim());
            bookService.addBook(bookTitleField.getText(), bookAuthorField.getText(), bookCategoryField.getText(), qty);
            Theme.showInfo(this, "Book added successfully!");
            clearBookForm();
            refreshBooksTable("");
        } catch (NumberFormatException ex) {
            Theme.showError(this, "Please enter a valid numeric quantity.");
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleUpdateBook() {
        if (bookIdField.getText().trim().isEmpty()) {
            Theme.showError(this, "Select a book from the table first.");
            return;
        }
        try {
            int id = Integer.parseInt(bookIdField.getText().trim());
            int qty = Integer.parseInt(bookQuantityField.getText().trim());
            bookService.updateBook(id, bookTitleField.getText(), bookAuthorField.getText(), bookCategoryField.getText(), qty);
            Theme.showInfo(this, "Book updated successfully!");
            clearBookForm();
            refreshBooksTable("");
        } catch (NumberFormatException ex) {
            Theme.showError(this, "Please enter a valid numeric quantity.");
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleDeleteBook() {
        if (bookIdField.getText().trim().isEmpty()) {
            Theme.showError(this, "Select a book from the table to delete.");
            return;
        }
        if (!Theme.confirm(this, "Delete '" + bookTitleField.getText() + "'?")) {
            return;
        }
        try {
            int id = Integer.parseInt(bookIdField.getText().trim());
            bookService.deleteBook(id);
            Theme.showInfo(this, "Book deleted successfully!");
            clearBookForm();
            refreshBooksTable("");
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearBookForm() {
        bookIdField.setText("");
        bookTitleField.setText("");
        bookAuthorField.setText("");
        bookCategoryField.setText("");
        bookQuantityField.setText("");
        booksTable.clearSelection();
    }

    // ==================== 3. MANAGE STUDENTS PANEL ====================
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Manage Students");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);

        studentsTableModel = new DefaultTableModel(
            new String[]{"ID", "Roll No", "Full Name", "Username", "Email", "Department"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable studentsTable = new JTable(studentsTableModel);
        Theme.styleTable(studentsTable);

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        JPanel formCard = Theme.createCardPanel();
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel formTitle = new JLabel("Register New Student");
        formTitle.setFont(Theme.FONT_SUBTITLE);
        formTitle.setForeground(Theme.NAVY_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(formTitle, gbc);

        stuFullNameField = Theme.createTextField();
        stuRollField = Theme.createTextField();
        stuDeptField = Theme.createTextField();
        stuEmailField = Theme.createTextField();
        stuUsernameField = Theme.createTextField();
        stuPasswordField = Theme.createPasswordField();

        int y = 1;
        y = addFormRow(formCard, gbc, y, "Full Name", stuFullNameField);
        y = addFormRow(formCard, gbc, y, "Roll Number", stuRollField);
        y = addFormRow(formCard, gbc, y, "Department", stuDeptField);
        y = addFormRow(formCard, gbc, y, "Email", stuEmailField);
        y = addFormRow(formCard, gbc, y, "Username", stuUsernameField);
        y = addFormRow(formCard, gbc, y, "Password", stuPasswordField);

        JButton registerBtn = Theme.createSuccessButton("Register Student");
        registerBtn.addActionListener(e -> handleRegisterStudent());
        gbc.gridy = y;
        gbc.insets = new Insets(14, 0, 0, 0);
        formCard.add(registerBtn, gbc);

        gbc.gridy = y + 1;
        gbc.weighty = 1.0;
        formCard.add(Box.createVerticalGlue(), gbc);

        panel.add(title, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.EAST);
        return panel;
    }

    private void refreshStudentsTable() {
        try {
            List<Student> students = authService.getAllStudents();
            studentsTableModel.setRowCount(0);
            for (Student s : students) {
                studentsTableModel.addRow(new Object[]{
                    s.getUserId(), s.getRollNumber(), s.getFullName(),
                    s.getUsername(), s.getEmail(), s.getDepartment()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleRegisterStudent() {
        try {
            authService.registerStudent(
                stuUsernameField.getText(),
                new String(stuPasswordField.getPassword()),
                stuFullNameField.getText(),
                stuEmailField.getText(),
                stuRollField.getText(),
                stuDeptField.getText()
            );
            Theme.showInfo(this, "Student registered successfully!");
            stuUsernameField.setText("");
            stuPasswordField.setText("");
            stuFullNameField.setText("");
            stuEmailField.setText("");
            stuRollField.setText("");
            stuDeptField.setText("");
            refreshStudentsTable();
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    // ==================== 4. BORROW & RETURN PANEL ====================
    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Top Header + Filter Buttons
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Borrowing & Returning");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        JButton allBtn = Theme.createSecondaryButton("All Records");
        JButton issuedBtn = Theme.createPrimaryButton("Issued Only");
        JButton returnSelectedBtn = Theme.createSuccessButton("Return Selected Book");

        allBtn.addActionListener(e -> {
            showIssuedOnly = false;
            loadBorrowRecordsTable();
        });
        issuedBtn.addActionListener(e -> {
            showIssuedOnly = true;
            loadBorrowRecordsTable();
        });
        returnSelectedBtn.addActionListener(e -> handleAdminReturnBook());

        filterPanel.add(allBtn);
        filterPanel.add(issuedBtn);
        filterPanel.add(returnSelectedBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);

        // Borrow Records Table
        borrowTableModel = new DefaultTableModel(
            new String[]{"Record ID", "Book Title", "Student Name", "Borrow Date", "Due Date", "Return Date", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        borrowTable = new JTable(borrowTableModel);
        Theme.styleTable(borrowTable);

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(borrowTable), BorderLayout.CENTER);

        // Issue Book Form Card (Bottom)
        JPanel issueCard = Theme.createCardPanel();
        issueCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        JLabel issueLbl = new JLabel("Issue Book:");
        issueLbl.setFont(Theme.FONT_BODY_BOLD);
        issueLbl.setForeground(Theme.NAVY_DARK);

        issueStudentCombo = new JComboBox<>();
        issueStudentCombo.setPreferredSize(new Dimension(240, 34));
        issueStudentCombo.setFont(Theme.FONT_BODY);

        issueBookCombo = new JComboBox<>();
        issueBookCombo.setPreferredSize(new Dimension(280, 34));
        issueBookCombo.setFont(Theme.FONT_BODY);

        JButton issueBtn = Theme.createPrimaryButton("Issue Book");
        issueBtn.addActionListener(e -> handleAdminIssueBook());

        issueCard.add(issueLbl);
        issueCard.add(new JLabel("Student:"));
        issueCard.add(issueStudentCombo);
        issueCard.add(new JLabel("Available Book:"));
        issueCard.add(issueBookCombo);
        issueCard.add(issueBtn);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(issueCard, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshBorrowPanel() {
        loadBorrowRecordsTable();
        try {
            issueStudentCombo.removeAllItems();
            for (Student s : authService.getAllStudents()) {
                issueStudentCombo.addItem(new StudentItem(s.getUserId(), s.getFullName() + " (" + s.getRollNumber() + ")"));
            }
            issueBookCombo.removeAllItems();
            for (Book b : bookService.getAvailableBooks()) {
                issueBookCombo.addItem(new BookItem(b.getBookId(), b.getTitle() + " [" + b.getAvailableQuantity() + " left]"));
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void loadBorrowRecordsTable() {
        try {
            List<BorrowRecord> records = showIssuedOnly
                ? borrowService.getIssuedBorrowRecords()
                : borrowService.getAllBorrowRecords();
            borrowTableModel.setRowCount(0);
            for (BorrowRecord r : records) {
                borrowTableModel.addRow(new Object[]{
                    r.getRecordId(), r.getBookTitle(), r.getStudentName(),
                    r.getBorrowDate(), r.getDueDate(),
                    r.getReturnDate() != null ? r.getReturnDate() : "-",
                    r.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdminIssueBook() {
        StudentItem studentItem = (StudentItem) issueStudentCombo.getSelectedItem();
        BookItem bookItem = (BookItem) issueBookCombo.getSelectedItem();
        if (studentItem == null || bookItem == null) {
            Theme.showError(this, "Please select both a student and an available book.");
            return;
        }
        try {
            borrowService.borrowBook(studentItem.id, bookItem.id);
            Theme.showInfo(this, "Book issued successfully!");
            refreshBorrowPanel();
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdminReturnBook() {
        int row = borrowTable.getSelectedRow();
        if (row == -1) {
            Theme.showError(this, "Select a borrow record from the table to return.");
            return;
        }
        int recordId = (Integer) borrowTableModel.getValueAt(row, 0);
        try {
            borrowService.returnBook(recordId);
            Theme.showInfo(this, "Book returned successfully!");
            refreshBorrowPanel();
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private int addFormRow(JPanel form, GridBagConstraints gbc, int y, String labelText, JTextField field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_MUTED);
        gbc.gridy = y++;
        gbc.insets = new Insets(4, 0, 2, 0);
        form.add(lbl, gbc);

        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(field, gbc);
        return y;
    }

    private record StudentItem(int id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record BookItem(int id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
