package com.example.bookvault;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Modern Java Desktop GUI for Corporate / Enterprise Library Management System.
 * Pure Java AWT/Swing and SQLite/MySQL JDBC. Zero Spring Boot!
 */
public class LibraryDesktopApp extends JFrame {

    // Professional Corporate Theme Colors
    private static final Color COLOR_BG = new Color(248, 250, 252);          // Slate 50
    private static final Color COLOR_CARD = new Color(255, 255, 255);        // Pure White
    private static final Color COLOR_HEADER = new Color(15, 23, 42);         // Slate 900
    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);       // Royal Blue 600
    private static final Color COLOR_ACCENT = new Color(13, 148, 136);       // Teal 600
    private static final Color COLOR_TEXT = new Color(30, 41, 59);           // Slate 800
    private static final Color COLOR_BORDER = new Color(226, 232, 240);      // Slate 200

    // Form Fields
    private JTextField txtId;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JComboBox<String> cmbGenre;
    private JTextField txtIsbn;
    private JTextField txtQuantity;
    private JComboBox<String> cmbStatus;
    private JComboBox<Integer> cmbRating;
    private JTextField txtNotes;
    private JTextField txtSearch;

    // Table
    private JTable tblBooks;
    private DefaultTableModel modelBooks;

    // Lend / Return Fields
    private JTextField txtLendId;
    private JTextField txtEmployee;
    private JComboBox<String> cmbDepartment;
    private JTextField txtDueDate;
    private JTextField txtReturnId;

    public LibraryDesktopApp() {
        initUI();
        refreshBooksTable();
    }

    private void initUI() {
        setTitle("BookVault - Corporate Library Management System");
        setSize(1150, 740);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);

        // Header Rail (Corporate Slate 900)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_HEADER);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lblBrand = new JLabel("🏢 BookVault Corporate Library");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Enterprise Resource & Learning Center  ");
        lblTag.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTag.setForeground(new Color(148, 163, 184));

        JButton btnLogout = createStyledButton("🚪 Logout", new Color(225, 29, 72));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out from the corporate portal?", "Logout Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, "Logged out successfully.");
                clearForm();
            }
        });

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setBackground(COLOR_HEADER);
        rightHeader.add(lblTag);
        rightHeader.add(btnLogout);

        headerPanel.add(lblBrand, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        // Main Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(COLOR_CARD);

        tabbedPane.addTab("📚 Corporate Catalog & Inventory", createBooksPanel());
        tabbedPane.addTab("🔄 Employee Checkout & Returns", createLendingPanel());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);
    }

    // =========================================================================
    // TAB 1: CORPORATE CATALOG & INVENTORY PANEL
    // =========================================================================
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Form Card (Left)
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(COLOR_CARD);
        formCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                " Catalog Details ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_PRIMARY));
        formCard.setPreferredSize(new Dimension(380, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(241, 245, 249));

        txtTitle = new JTextField(15);
        txtAuthor = new JTextField(15);

        String[] domains = {"Technology & Cloud", "Software Engineering", "AI & Machine Learning",
                "Business Strategy", "Product Management", "Leadership & Management", "Finance & Economics", "Other"};
        cmbGenre = new JComboBox<>(domains);

        txtIsbn = new JTextField("978-", 15);
        txtQuantity = new JTextField("1", 15);

        String[] statuses = {"Available", "Issued", "Reserved"};
        cmbStatus = new JComboBox<>(statuses);

        Integer[] ratings = {5, 4, 3, 2, 1};
        cmbRating = new JComboBox<>(ratings);

        txtNotes = new JTextField(15);

        addFormField(formCard, gbc, "Book Code (ID):", txtId);
        addFormField(formCard, gbc, "Title *:", txtTitle);
        addFormField(formCard, gbc, "Author *:", txtAuthor);
        addFormField(formCard, gbc, "Domain / Category:", cmbGenre);
        addFormField(formCard, gbc, "ISBN Number:", txtIsbn);
        addFormField(formCard, gbc, "Copies (Quantity):", txtQuantity);
        addFormField(formCard, gbc, "Status:", cmbStatus);
        addFormField(formCard, gbc, "Rating (1-5):", cmbRating);
        addFormField(formCard, gbc, "Edition / Notes:", txtNotes);

        // Buttons
        JPanel pnlBtns = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlBtns.setBackground(COLOR_CARD);
        pnlBtns.setBorder(new EmptyBorder(10, 0, 5, 0));

        JButton btnAdd = createStyledButton("➕ Add Book", COLOR_PRIMARY);
        JButton btnUpdate = createStyledButton("✏️ Update Info", COLOR_ACCENT);
        JButton btnDelete = createStyledButton("🗑️ Delete", new Color(225, 29, 72));
        JButton btnClear = createStyledButton("🔄 Reset Form", new Color(100, 116, 139));

        btnAdd.addActionListener(e -> onAddBook());
        btnUpdate.addActionListener(e -> onUpdateBook());
        btnDelete.addActionListener(e -> onDeleteBook());
        btnClear.addActionListener(e -> clearForm());

        pnlBtns.add(btnAdd);
        pnlBtns.add(btnUpdate);
        pnlBtns.add(btnDelete);
        pnlBtns.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formCard.add(pnlBtns, gbc);

        // Right Card (Search & Table)
        JPanel rightCard = new JPanel(new BorderLayout(8, 8));
        rightCard.setBackground(COLOR_CARD);
        rightCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                " Enterprise Inventory ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), COLOR_PRIMARY));

        // Search Bar
        JPanel searchBar = new JPanel(new BorderLayout(8, 8));
        searchBar.setBackground(COLOR_CARD);
        searchBar.setBorder(new EmptyBorder(6, 8, 6, 8));

        txtSearch = new JTextField();
        JButton btnSearch = createStyledButton("🔍 Search Catalog", COLOR_PRIMARY);
        JButton btnReset = createStyledButton("Show All", COLOR_ACCENT);

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        searchActions.setBackground(COLOR_CARD);
        searchActions.add(btnSearch);
        searchActions.add(btnReset);

        searchBar.add(new JLabel(" Search Title / Author / Domain: "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchActions, BorderLayout.EAST);

        btnSearch.addActionListener(e -> onSearchBooks());
        txtSearch.addActionListener(e -> onSearchBooks());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshBooksTable();
        });

        // Books Table
        String[] columns = {"ID", "Title", "Author", "Domain", "ISBN", "Qty", "Status", "Issued To", "Department", "Due Date"};
        modelBooks = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblBooks = new JTable(modelBooks);
        tblBooks.setRowHeight(26);
        tblBooks.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblBooks.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblBooks.getTableHeader().setBackground(new Color(241, 245, 249));

        tblBooks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblBooks.getSelectedRow() != -1) {
                int row = tblBooks.getSelectedRow();
                txtId.setText(modelBooks.getValueAt(row, 0).toString());
                txtTitle.setText(modelBooks.getValueAt(row, 1).toString());
                txtAuthor.setText(modelBooks.getValueAt(row, 2).toString());
                cmbGenre.setSelectedItem(modelBooks.getValueAt(row, 3));
                txtIsbn.setText(modelBooks.getValueAt(row, 4) != null ? modelBooks.getValueAt(row, 4).toString() : "");
                txtQuantity.setText(modelBooks.getValueAt(row, 5) != null ? modelBooks.getValueAt(row, 5).toString() : "1");
                cmbStatus.setSelectedItem(modelBooks.getValueAt(row, 6));

                txtLendId.setText(txtId.getText());
                txtReturnId.setText(txtId.getText());
            }
        });

        rightCard.add(searchBar, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(tblBooks), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // TAB 2: EMPLOYEE CHECKOUT & RETURNS PANEL
    // =========================================================================
    private JPanel createLendingPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // CHECKOUT CARD
        JPanel lendCard = new JPanel(new GridBagLayout());
        lendCard.setBackground(COLOR_CARD);
        lendCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                " 📤 Employee Book Checkout ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 15), COLOR_PRIMARY));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtLendId = new JTextField(12);
        txtEmployee = new JTextField(12);

        String[] depts = {"Engineering", "R&D", "Product", "DevOps & Cloud", "Data & AI", "Finance", "HR", "Operations"};
        cmbDepartment = new JComboBox<>(depts);

        txtDueDate = new JTextField(LocalDate.now().plusDays(21).toString(), 12);
        JButton btnLend = createStyledButton("Confirm Checkout", COLOR_PRIMARY);

        btnLend.addActionListener(e -> onLendBook());

        addFormField(lendCard, gbc, "Book ID:", txtLendId);
        addFormField(lendCard, gbc, "Employee Name / ID *:", txtEmployee);
        addFormField(lendCard, gbc, "Department:", cmbDepartment);
        addFormField(lendCard, gbc, "Due Date (YYYY-MM-DD):", txtDueDate);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        lendCard.add(btnLend, gbc);

        // RETURN CARD
        JPanel returnCard = new JPanel(new GridBagLayout());
        returnCard.setBackground(COLOR_CARD);
        returnCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                " 📥 Record Returned Book ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 15), COLOR_ACCENT));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtReturnId = new JTextField(12);
        JButton btnReturn = createStyledButton("Record Return & Restock", COLOR_ACCENT);

        btnReturn.addActionListener(e -> onReturnBook());

        addFormField(returnCard, gbc, "Book ID to Return:", txtReturnId);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        returnCard.add(btnReturn, gbc);

        panel.add(lendCard);
        panel.add(returnCard);

        return panel;
    }

    // =========================================================================
    // ACTIONS & DB LOGIC
    // =========================================================================

    private void onAddBook() {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and Author are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String genre = (String) cmbGenre.getSelectedItem();
        String isbn = txtIsbn.getText().trim();
        int qty = 1;
        try { qty = Integer.parseInt(txtQuantity.getText().trim()); } catch (Exception ignored) {}
        String status = (String) cmbStatus.getSelectedItem();
        int rating = (Integer) cmbRating.getSelectedItem();
        String notes = txtNotes.getText().trim();

        int id = Database.addBook(title, author, genre, isbn, qty, status, rating, notes);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "Book added to corporate catalog with ID: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshBooksTable();
        }
    }

    private void onUpdateBook() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String genre = (String) cmbGenre.getSelectedItem();
        String isbn = txtIsbn.getText().trim();
        int qty = 1;
        try { qty = Integer.parseInt(txtQuantity.getText().trim()); } catch (Exception ignored) {}
        String status = (String) cmbStatus.getSelectedItem();
        int rating = (Integer) cmbRating.getSelectedItem();
        String notes = txtNotes.getText().trim();

        if (Database.updateBook(id, title, author, genre, isbn, qty, status, rating, notes)) {
            JOptionPane.showMessageDialog(this, "Corporate catalog updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshBooksTable();
        }
    }

    private void onDeleteBook() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a book from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Remove book ID " + idStr + " from corporate inventory?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (Database.deleteBook(id)) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully from inventory.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshBooksTable();
            }
        }
    }

    private void onLendBook() {
        String idStr = txtLendId.getText().trim();
        String employee = txtEmployee.getText().trim();

        if (idStr.isEmpty() || employee.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Book ID and Employee Name / ID.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        String dept = (String) cmbDepartment.getSelectedItem();
        String today = LocalDate.now().toString();
        String due = txtDueDate.getText().trim();

        if (Database.lendBook(id, employee, dept, today, due)) {
            JOptionPane.showMessageDialog(this, "Book successfully issued to " + employee + " (" + dept + ").\nDue Date: " + due, "Book Issued", JOptionPane.INFORMATION_MESSAGE);
            txtLendId.setText("");
            txtEmployee.setText("");
            refreshBooksTable();
        } else {
            JOptionPane.showMessageDialog(this, "Book ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onReturnBook() {
        String idStr = txtReturnId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Book ID to record return.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        if (Database.returnBook(id)) {
            JOptionPane.showMessageDialog(this, "Book returned successfully and marked Available.", "Restocked", JOptionPane.INFORMATION_MESSAGE);
            txtReturnId.setText("");
            refreshBooksTable();
        } else {
            JOptionPane.showMessageDialog(this, "Book ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSearchBooks() {
        String query = txtSearch.getText().trim().toLowerCase();
        modelBooks.setRowCount(0);

        List<Map<String, Object>> books = Database.getAllBooks();
        for (Map<String, Object> b : books) {
            String title = ((String) b.get("title")).toLowerCase();
            String author = ((String) b.get("author")).toLowerCase();
            String genre = b.get("genre") != null ? ((String) b.get("genre")).toLowerCase() : "";

            if (title.contains(query) || author.contains(query) || genre.contains(query)) {
                modelBooks.addRow(new Object[]{
                        b.get("id"),
                        b.get("title"),
                        b.get("author"),
                        b.get("genre"),
                        b.get("isbn") != null ? b.get("isbn") : "-",
                        b.get("quantity") != null ? b.get("quantity") : 1,
                        b.get("status"),
                        b.get("lentTo") != null ? b.get("lentTo") : "-",
                        b.get("department") != null ? b.get("department") : "-",
                        b.get("dueDate") != null ? b.get("dueDate") : "-"
                });
            }
        }
    }

    private void refreshBooksTable() {
        modelBooks.setRowCount(0);
        List<Map<String, Object>> books = Database.getAllBooks();
        for (Map<String, Object> b : books) {
            modelBooks.addRow(new Object[]{
                    b.get("id"),
                    b.get("title"),
                    b.get("author"),
                    b.get("genre"),
                    b.get("isbn") != null ? b.get("isbn") : "-",
                    b.get("quantity") != null ? b.get("quantity") : 1,
                    b.get("status"),
                    b.get("lentTo") != null ? b.get("lentTo") : "-",
                    b.get("department") != null ? b.get("department") : "-",
                    b.get("dueDate") != null ? b.get("dueDate") : "-"
            });
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        cmbGenre.setSelectedIndex(0);
        txtIsbn.setText("978-");
        txtQuantity.setText("1");
        cmbStatus.setSelectedIndex(0);
        cmbRating.setSelectedItem(5);
        txtNotes.setText("");
        tblBooks.clearSelection();
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, JComponent comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        panel.add(comp, gbc);
        gbc.gridy++;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryDesktopApp().setVisible(true));
    }
}
