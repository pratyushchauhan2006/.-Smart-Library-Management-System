package com.smartlibrary.gui;

import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.BorrowRecord;
import com.smartlibrary.model.Student;
import com.smartlibrary.service.BookService;
import com.smartlibrary.service.BorrowService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Student Dashboard GUI with sidebar navigation, statistics cards,
 * book search/borrowing, returning books, and borrowing history.
 */
public class StudentDashboardFrame extends JFrame {
    private final Student student;
    private final BookService bookService = new BookService();
    private final BorrowService borrowService = new BorrowService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private JButton navOverviewBtn;
    private JButton navBrowseBtn;
    private JButton navHistoryBtn;

    // Overview stats
    private final JLabel availableBooksLbl = new JLabel("0");
    private final JLabel activeBorrowsLbl = new JLabel("0");
    private final JLabel totalHistoryLbl = new JLabel("0");
    private DefaultTableModel activeBorrowsModel;
    private JTable activeBorrowsTable;

    // Browse & Search Books
    private DefaultTableModel browseBooksModel;
    private JTable browseBooksTable;
    private JTextField searchField;
    private JCheckBox availableOnlyCheck;

    // Borrowing History
    private DefaultTableModel historyModel;
    private JTable historyTable;

    public StudentDashboardFrame(Student student) {
        this.student = student;
        setTitle(student.getDashboardTitle());
        setSize(1120, 700);
        setMinimumSize(new Dimension(920, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(Theme.BG_LIGHT);
        contentPanel.add(createOverviewPanel(), "OVERVIEW");
        contentPanel.add(createBrowsePanel(), "BROWSE");
        contentPanel.add(createHistoryPanel(), "HISTORY");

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

        JLabel role = new JLabel("   Student Portal");
        role.setFont(Theme.FONT_SMALL);
        role.setForeground(new Color(147, 197, 253));

        navOverviewBtn = Theme.createSidebarButton("Dashboard Overview");
        navBrowseBtn = Theme.createSidebarButton("Browse & Search Books");
        navHistoryBtn = Theme.createSidebarButton("My Borrowing History");

        navOverviewBtn.addActionListener(e -> switchTab("OVERVIEW", navOverviewBtn));
        navBrowseBtn.addActionListener(e -> switchTab("BROWSE", navBrowseBtn));
        navHistoryBtn.addActionListener(e -> switchTab("HISTORY", navHistoryBtn));

        JLabel userLbl = new JLabel("<html><div style='width:180px;'>" + student.getDisplayGreeting() + "</div></html>");
        userLbl.setFont(Theme.FONT_SMALL);
        userLbl.setForeground(new Color(203, 213, 225));
        userLbl.setBorder(BorderFactory.createEmptyBorder(0, 18, 10, 18));

        JButton logoutBtn = Theme.createDangerButton("Logout");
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
        sidebar.add(navBrowseBtn);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navHistoryBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(userLbl);
        sidebar.add(logoutWrap);

        return sidebar;
    }

    private void switchTab(String cardName, JButton activeBtn) {
        Theme.setSidebarButtonActive(navOverviewBtn, activeBtn == navOverviewBtn);
        Theme.setSidebarButtonActive(navBrowseBtn, activeBtn == navBrowseBtn);
        Theme.setSidebarButtonActive(navHistoryBtn, activeBtn == navHistoryBtn);

        cardLayout.show(contentPanel, cardName);

        switch (cardName) {
            case "OVERVIEW" -> refreshOverview();
            case "BROWSE" -> refreshBrowseTable();
            case "HISTORY" -> refreshHistoryTable();
        }
    }

    // ==================== 1. OVERVIEW PANEL ====================
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Student Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);
        JLabel sub = new JLabel(student.getRoleDescription());
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(Theme.createStatCard("Available Books", availableBooksLbl, Theme.SUCCESS_GREEN));
        statsGrid.add(Theme.createStatCard("Currently Borrowed (Max " + student.getMaxBorrowLimit() + ")", activeBorrowsLbl, Theme.WARNING_AMBER));
        statsGrid.add(Theme.createStatCard("Total Books Borrowed", totalHistoryLbl, Theme.BLUE_ACCENT));

        JPanel topWrap = new JPanel(new BorderLayout(0, 18));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(statsGrid, BorderLayout.CENTER);

        JPanel activeCard = Theme.createCardPanel();
        activeCard.setLayout(new BorderLayout(0, 10));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("My Currently Borrowed Books");
        tableTitle.setFont(Theme.FONT_SUBTITLE);
        tableTitle.setForeground(Theme.NAVY_DARK);

        JButton returnBtn = Theme.createSuccessButton("Return Selected Book");
        returnBtn.addActionListener(e -> handleReturnFromTable(activeBorrowsTable, activeBorrowsModel));

        cardHeader.add(tableTitle, BorderLayout.WEST);
        cardHeader.add(returnBtn, BorderLayout.EAST);

        activeBorrowsModel = new DefaultTableModel(
            new String[]{"Record ID", "Book Title", "Borrow Date", "Due Date", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activeBorrowsTable = new JTable(activeBorrowsModel);
        Theme.styleTable(activeBorrowsTable);

        activeCard.add(cardHeader, BorderLayout.NORTH);
        activeCard.add(new JScrollPane(activeBorrowsTable), BorderLayout.CENTER);

        panel.add(topWrap, BorderLayout.NORTH);
        panel.add(activeCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshOverview() {
        try {
            List<Book> available = bookService.getAvailableBooks();
            List<BorrowRecord> active = borrowService.getActiveBorrowsByStudent(student.getUserId());
            List<BorrowRecord> history = borrowService.getBorrowHistoryByStudent(student.getUserId());

            availableBooksLbl.setText(String.valueOf(available.size()));
            activeBorrowsLbl.setText(String.valueOf(active.size()));
            totalHistoryLbl.setText(String.valueOf(history.size()));

            activeBorrowsModel.setRowCount(0);
            for (BorrowRecord r : active) {
                activeBorrowsModel.addRow(new Object[]{
                    r.getRecordId(), r.getBookTitle(), r.getBorrowDate(), r.getDueDate(), r.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    // ==================== 2. BROWSE & SEARCH BOOKS PANEL ====================
    private JPanel createBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        JLabel title = new JLabel("Browse & Search Books");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        searchField = Theme.createTextField();
        searchField.setPreferredSize(new Dimension(230, 36));
        searchField.setToolTipText("Search by book title or author");
        searchField.addActionListener(e -> refreshBrowseTable());

        availableOnlyCheck = new JCheckBox("Available Only");
        availableOnlyCheck.setFont(Theme.FONT_BODY);
        availableOnlyCheck.setBackground(Theme.BG_LIGHT);
        availableOnlyCheck.addActionListener(e -> refreshBrowseTable());

        JButton searchBtn = Theme.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> refreshBrowseTable());

        JButton borrowBtn = Theme.createSuccessButton("Borrow Selected Book");
        borrowBtn.addActionListener(e -> handleBorrowSelected());

        controls.add(availableOnlyCheck);
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(borrowBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(controls, BorderLayout.EAST);

        browseBooksModel = new DefaultTableModel(
            new String[]{"Book ID", "Title", "Author", "Category", "Total Qty", "Available", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        browseBooksTable = new JTable(browseBooksModel);
        Theme.styleTable(browseBooksTable);

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(browseBooksTable), BorderLayout.CENTER);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshBrowseTable() {
        try {
            String keyword = searchField.getText();
            List<Book> books = (keyword == null || keyword.trim().isEmpty())
                ? bookService.getAllBooks()
                : bookService.searchBooks(keyword);

            browseBooksModel.setRowCount(0);
            for (Book b : books) {
                if (availableOnlyCheck.isSelected() && b.getAvailableQuantity() <= 0) {
                    continue;
                }
                browseBooksModel.addRow(new Object[]{
                    b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    b.getQuantity(), b.getAvailableQuantity(), b.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleBorrowSelected() {
        int row = browseBooksTable.getSelectedRow();
        if (row == -1) {
            Theme.showError(this, "Please select a book from the table to borrow.");
            return;
        }
        int bookId = (Integer) browseBooksModel.getValueAt(row, 0);
        String bookTitle = browseBooksModel.getValueAt(row, 1).toString();
        if (!Theme.confirm(this, "Borrow '" + bookTitle + "' for 14 days?")) {
            return;
        }
        try {
            borrowService.borrowBook(student.getUserId(), bookId);
            Theme.showInfo(this, "Successfully borrowed '" + bookTitle + "'!");
            refreshBrowseTable();
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    // ==================== 3. BORROWING HISTORY PANEL ====================
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("My Borrowing History");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_DARK);

        JButton returnBtn = Theme.createSuccessButton("Return Selected Book");
        returnBtn.addActionListener(e -> handleReturnFromTable(historyTable, historyModel));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(returnBtn, BorderLayout.EAST);

        historyModel = new DefaultTableModel(
            new String[]{"Record ID", "Book Title", "Borrow Date", "Due Date", "Return Date", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        Theme.styleTable(historyTable);

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshHistoryTable() {
        try {
            List<BorrowRecord> history = borrowService.getBorrowHistoryByStudent(student.getUserId());
            historyModel.setRowCount(0);
            for (BorrowRecord r : history) {
                historyModel.addRow(new Object[]{
                    r.getRecordId(), r.getBookTitle(), r.getBorrowDate(), r.getDueDate(),
                    r.getReturnDate() != null ? r.getReturnDate() : "-", r.getStatus()
                });
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleReturnFromTable(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            Theme.showError(this, "Please select an issued book record to return.");
            return;
        }
        int recordId = (Integer) model.getValueAt(row, 0);
        try {
            borrowService.returnBook(recordId);
            Theme.showInfo(this, "Book returned successfully!");
            refreshOverview();
            refreshHistoryTable();
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
